package com.awaazswap.app.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.AutomaticGainControl
import android.media.audiofx.NoiseSuppressor
import android.os.Build
import com.awaazswap.app.data.AmbienceMode
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import okio.ByteString.Companion.toByteString
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

enum class ConnectionState {
    IDLE, CONNECTING, LIVE, PREVIEW, ERROR
}

class LiveVoiceEngine(
    private val onStatus: (String) -> Unit,
    private val onState: (ConnectionState) -> Unit,
    private val onLevel: (Float) -> Unit
) {
    private val sampleRate = 16000
    private val channelIn = AudioFormat.CHANNEL_IN_MONO
    private val channelOut = AudioFormat.CHANNEL_OUT_MONO
    private val encoding = AudioFormat.ENCODING_PCM_16BIT

    private val client = OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS)
        .connectTimeout(12, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var recorder: AudioRecord? = null
    private var player: AudioTrack? = null
    private var captureThread: Thread? = null
    private val running = AtomicBoolean(false)
    private var localPreview = false

    private var currentPreset = "teen_guy_bright"
    private var currentPitch = 0f
    private var currentIntensity = 1.0f
    private var currentSilly = false
    private var currentAmbience = AmbienceMode.NONE

    fun buildWsUrl(baseUrl: String, roomId: String): String? {
        val cleaned = baseUrl.trim().trimEnd('/')
        if (!cleaned.startsWith("ws://") && !cleaned.startsWith("wss://")) return null
        val encodedRoom = URLEncoder.encode(roomId.trim().ifEmpty { "bhai-room-1" }, StandardCharsets.UTF_8.name())
        return "$cleaned/ws/call/$encodedRoom"
    }

    @SuppressLint("MissingPermission")
    fun start(
        baseUrl: String,
        roomId: String,
        presetId: String,
        pitchOffset: Float,
        intensity: Float,
        sillyMode: Boolean,
        ambience: AmbienceMode,
        previewOnly: Boolean
    ): Boolean {
        if (running.get()) stop()
        localPreview = previewOnly
        currentPreset = presetId
        currentPitch = pitchOffset
        currentIntensity = intensity
        currentSilly = sillyMode
        currentAmbience = ambience

        val minBuf = AudioRecord.getMinBufferSize(sampleRate, channelIn, encoding)
        if (minBuf <= 0) {
            onState(ConnectionState.ERROR)
            onStatus("Device mic does not support 16kHz PCM.")
            return false
        }
        val bufSize = (minBuf * 2).coerceAtLeast(3200)

        val rec = AudioRecord(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            sampleRate,
            channelIn,
            encoding,
            bufSize
        )
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            rec.release()
            onState(ConnectionState.ERROR)
            onStatus("Microphone init failed.")
            return false
        }

        try {
            if (AcousticEchoCanceler.isAvailable()) AcousticEchoCanceler.create(rec.audioSessionId)?.enabled = true
            if (NoiseSuppressor.isAvailable()) NoiseSuppressor.create(rec.audioSessionId)?.enabled = true
            if (AutomaticGainControl.isAvailable()) AutomaticGainControl.create(rec.audioSessionId)?.enabled = true
        } catch (_: Exception) {
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(if (previewOnly) AudioAttributes.USAGE_MEDIA else AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(encoding)
                    .setSampleRate(sampleRate)
                    .setChannelMask(channelOut)
                    .build()
            )
            .setBufferSizeInBytes(bufSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        recorder = rec
        player = track
        running.set(true)
        rec.startRecording()
        track.play()

        if (!previewOnly) {
            val wsUrl = buildWsUrl(baseUrl, roomId)
            if (wsUrl == null) {
                stop()
                onState(ConnectionState.ERROR)
                onStatus("Enter a valid wss:// (or ws://) server URL.")
                return false
            }
            onState(ConnectionState.CONNECTING)
            onStatus("Connecting to $roomId...")
            val req = Request.Builder().url(wsUrl).build()
            webSocket = client.newWebSocket(req, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    syncConfig(currentPreset, currentPitch, currentIntensity, currentSilly, currentAmbience)
                    onState(ConnectionState.LIVE)
                    onStatus("Live in room: $roomId")
                }

                override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                    val arr = bytes.toByteArray()
                    if (running.get() && arr.isNotEmpty()) {
                        player?.write(arr, 0, arr.size)
                    }
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    onState(ConnectionState.ERROR)
                    onStatus("Server error: ${t.message ?: "check connection"}")
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    onState(ConnectionState.IDLE)
                    onStatus("Disconnected")
                }
            })
        } else {
            onState(ConnectionState.PREVIEW)
            onStatus("Pre-call mic preview active (wear headphones)")
        }

        captureThread = Thread {
            val buf = ByteArray(3200)
            while (running.get()) {
                val read = recorder?.read(buf, 0, buf.size) ?: -1
                if (read > 0) {
                    val chunk = buf.copyOf(read)
                    onLevel(computeRms(chunk))
                    if (localPreview) {
                        player?.write(chunk, 0, chunk.size)
                    } else {
                        webSocket?.send(chunk.toByteString())
                    }
                }
            }
        }.apply {
            isDaemon = true
            start()
        }
        return true
    }

    private fun computeRms(pcm: ByteArray): Float {
        if (pcm.size < 2) return 0f
        var sum = 0.0
        var count = 0
        var i = 0
        while (i + 1 < pcm.size) {
            val sample = ((pcm[i + 1].toInt() shl 8) or (pcm[i].toInt() and 0xFF)).toShort()
            val norm = sample / 32768.0
            sum += norm * norm
            count++
            i += 2
        }
        return if (count == 0) 0f else kotlin.math.sqrt(sum / count).toFloat().coerceIn(0f, 1f)
    }

    fun syncConfig(presetId: String, pitchOffset: Float, intensity: Float, sillyMode: Boolean, ambience: AmbienceMode) {
        currentPreset = presetId
        currentPitch = pitchOffset
        currentIntensity = intensity
        currentSilly = sillyMode
        currentAmbience = ambience
        val ws = webSocket ?: return
        ws.send("preset:$presetId")
        ws.send("pitch:$pitchOffset")
        ws.send("intensity:$intensity")
        ws.send("silly:$sillyMode")
        ws.send("ambience:${ambience.id}")
    }

    fun setSpeakerMode(enabled: Boolean, context: Context) {
        val mgr = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        mgr.mode = AudioManager.MODE_IN_COMMUNICATION
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (enabled) {
                val speaker = mgr.availableCommunicationDevices.firstOrNull {
                    it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
                }
                if (speaker != null) mgr.setCommunicationDevice(speaker)
            } else {
                mgr.clearCommunicationDevice()
            }
        } else {
            @Suppress("DEPRECATION")
            mgr.isSpeakerphoneOn = enabled
        }
    }

    fun stop() {
        running.set(false)
        captureThread?.join(500)
        captureThread = null
        try { recorder?.stop() } catch (_: Exception) {}
        try { recorder?.release() } catch (_: Exception) {}
        recorder = null
        try { player?.stop() } catch (_: Exception) {}
        try { player?.release() } catch (_: Exception) {}
        player = null
        try { webSocket?.close(1000, "hangup") } catch (_: Exception) {}
        webSocket = null
        onLevel(0f)
        onState(ConnectionState.IDLE)
        onStatus("Idle")
    }
}
