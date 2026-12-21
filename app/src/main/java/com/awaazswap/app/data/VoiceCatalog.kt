package com.awaazswap.app.data

enum class VoiceCategory(val label: String) {
    ALL("All (36)"),
    YOUNG_MEN("Young Men"),
    ADULT_MEN("Adult Men"),
    DEEP_ELDER_MEN("Deep & Elder"),
    CHARACTER_MEN("Character & Media"),
    FUN_FX("Female, Kid & FX")
}

data class VoiceMode(
    val id: String,
    val name: String,
    val region: String,
    val category: VoiceCategory,
    val pitchSemitones: Float,
    val formantShift: Float,
    val warmthDb: Float,
    val clarityDb: Float,
    val drive: Float,
    val texture: String,
    val description: String
)

enum class AmbienceMode(val id: String, val label: String) {
    NONE("none", "Clean Studio"),
    RAIN("rain", "Soft Rain"),
    CAFE("cafe", "Café Lounge"),
    STADIUM("stadium", "Stadium Crowd"),
    TRAFFIC("traffic", "City Street")
}

object VoiceCatalog {
    val modes: List<VoiceMode> = listOf(
        // Young Men (16-29)
        VoiceMode("teen_guy_bright", "Teen / Campus Guy (16-19)", "Youth", VoiceCategory.YOUNG_MEN, 2.5f, 1.10f, -1.0f, 3.4f, 0.08f, "Bright Tenor", "Agile teenage male voice with crisp upper harmonics."),
        VoiceMode("college_bro_high", "College Bro High (19-23)", "Youth", VoiceCategory.YOUNG_MEN, 1.6f, 1.07f, 0.4f, 2.9f, 0.12f, "Energetic Tenor", "Upbeat campus guy with lively midrange."),
        VoiceMode("gamer_tenor", "Streamer Tenor (20-26)", "Creator", VoiceCategory.YOUNG_MEN, 0.8f, 1.04f, 1.5f, 3.6f, 0.14f, "Presence Mic", "Forward gaming-mic male clarity."),
        VoiceMode("lahori_yaar", "Lahori Yaar (22-29)", "Lahore", VoiceCategory.YOUNG_MEN, -0.4f, 1.01f, 2.0f, 2.6f, 0.18f, "Punchy Banter", "Expressive, warm conversational banter."),
        VoiceMode("pindi_boy_hype", "Pindi Boy Hype (18-25)", "Rawalpindi", VoiceCategory.YOUNG_MEN, 1.1f, 1.05f, 1.0f, 3.1f, 0.20f, "Street Crisp", "Fast, punchy street-smart male voice."),
        VoiceMode("indie_singer_male", "Soft Indie Male (22-30)", "Studio", VoiceCategory.YOUNG_MEN, 0.2f, 1.02f, 3.8f, 1.4f, 0.05f, "Smooth Airy", "Gentle, breathy, natural young man."),

        // Adult & Mid Men (25-52)
        VoiceMode("karachi_chill", "Karachi Casual (25-35)", "Karachi", VoiceCategory.ADULT_MEN, -1.5f, 0.96f, 3.0f, -0.4f, 0.12f, "Relaxed Baritone", "Laid-back conversational adult male."),
        VoiceMode("multani_soft", "Multani Soft (26-38)", "South Punjab", VoiceCategory.ADULT_MEN, -1.2f, 0.98f, 3.2f, 0.3f, 0.06f, "Melodic Smooth", "Gentle, rounded adult male timbre."),
        VoiceMode("islamabad_anchor", "Islamabad Anchor (30-45)", "Islamabad", VoiceCategory.ADULT_MEN, -2.5f, 0.94f, 4.5f, 1.8f, 0.08f, "Broadcast Baritone", "Polished, authoritative newsroom voice."),
        VoiceMode("corporate_exec", "Executive Baritone (35-50)", "Business", VoiceCategory.ADULT_MEN, -2.8f, 0.93f, 5.0f, 2.0f, 0.09f, "Commanding", "Calm, composed executive male."),
        VoiceMode("cricket_commentator", "Cricket Commentator (32-48)", "Sports", VoiceCategory.ADULT_MEN, -0.8f, 1.02f, 2.5f, 4.0f, 0.16f, "High-Projection", "Hyped stadium commentary projection."),
        VoiceMode("podcast_host_warm", "Podcast Host Warm (28-40)", "Media", VoiceCategory.ADULT_MEN, -2.1f, 0.95f, 5.2f, 2.8f, 0.10f, "Close-Mic Warm", "Rich studio podcast baritone."),
        VoiceMode("faisalabadi_jolly", "Faisalabadi Jolly (30-45)", "Faisalabad", VoiceCategory.ADULT_MEN, -0.9f, 1.00f, 2.8f, 2.2f, 0.17f, "Warm Punchy", "Lively, humorous adult male voice."),
        VoiceMode("mediator_calm", "Calm Counselor (34-48)", "Advisory", VoiceCategory.ADULT_MEN, -2.2f, 0.95f, 4.6f, 0.2f, 0.04f, "Velvet Low-Mid", "Soothing, steady, low-strain adult man."),

        // Deep & Elder Men (45-80+)
        VoiceMode("sindhi_warm", "Sindhi Warm Elder (52-65)", "Sindh", VoiceCategory.DEEP_ELDER_MEN, -3.0f, 0.93f, 5.0f, -1.0f, 0.10f, "Rounded Senior", "Balanced mature senior register."),
        VoiceMode("peshawari_deep", "Peshawari Deep (45-62)", "Peshawar / KP", VoiceCategory.DEEP_ELDER_MEN, -4.0f, 0.90f, 6.5f, -1.5f, 0.16f, "Chest Resonance", "Heavy low-frequency chest voice."),
        VoiceMode("quetta_baritone", "Quetta Rugged (48-65)", "Balochistan", VoiceCategory.DEEP_ELDER_MEN, -3.8f, 0.91f, 6.2f, -1.2f, 0.18f, "Dry Timber", "Steady, rugged deep male tone."),
        VoiceMode("grandfather_gentle", "Gentle Dada / Nana (70+)", "Senior 70+", VoiceCategory.DEEP_ELDER_MEN, -4.6f, 0.89f, 7.0f, -2.0f, 0.12f, "Elder Warmth", "Warm, unhurried grandfather timbre."),
        VoiceMode("old_sufi_sage", "Old Sage / Wise Man (75+)", "Senior 75+", VoiceCategory.DEEP_ELDER_MEN, -5.0f, 0.88f, 7.4f, -2.4f, 0.14f, "Storyteller Bass", "Calm, resonant elder narrator."),
        VoiceMode("sub_bass_man", "Sub-Bass Titan (Ultra-Low)", "Ultra-Low", VoiceCategory.DEEP_ELDER_MEN, -6.8f, 0.84f, 8.5f, -3.5f, 0.24f, "Sub Rumble", "Extreme low-end bass foundation."),
        VoiceMode("movie_trailer_bass", "Movie Trailer Bass", "Cinema", VoiceCategory.DEEP_ELDER_MEN, -6.0f, 0.85f, 8.0f, 1.5f, 0.26f, "Cinematic Boom", "Deep booming trailer voice with edge."),
        VoiceMode("patriarch_iron", "Iron Patriarch (60-72)", "Drama", VoiceCategory.DEEP_ELDER_MEN, -4.4f, 0.89f, 6.8f, 0.6f, 0.21f, "Authoritative Bass", "Heavy, commanding elder authority."),

        // Character & Media Men
        VoiceMode("chai_dhaba_uncle", "Chai Dhaba Uncle (55+)", "Street", VoiceCategory.CHARACTER_MEN, -3.5f, 0.92f, 4.0f, 1.2f, 0.32f, "Gritty Street", "Textured, expressive elder man."),
        VoiceMode("desi_dad", "Strict Desi Dad (45-60)", "Comedy", VoiceCategory.CHARACTER_MEN, -3.2f, 0.93f, 5.5f, -0.5f, 0.20f, "Stern Low-Mid", "Firm household authority."),
        VoiceMode("radio_rj", "Late-Night FM RJ", "Broadcast", VoiceCategory.CHARACTER_MEN, -2.0f, 0.95f, 6.0f, 3.5f, 0.22f, "FM Processed", "Compressed late-night radio man."),
        VoiceMode("news_reporter", "Breaking News", "Broadcast", VoiceCategory.CHARACTER_MEN, -1.0f, 0.99f, 3.0f, 3.2f, 0.14f, "Urgent Crisp", "Clear, urgent broadcast cadence."),
        VoiceMode("dramatic_villain", "Cinema Villain", "Drama", VoiceCategory.CHARACTER_MEN, -5.5f, 0.86f, 7.5f, -3.0f, 0.28f, "Dark Bass", "Deep pitch-dropped dramatic man."),
        VoiceMode("husky_detective", "Husky Detective (38-55)", "Noir", VoiceCategory.CHARACTER_MEN, -3.6f, 0.91f, 5.8f, 0.8f, 0.30f, "Noir Gravel", "Raspy late-night investigator."),
        VoiceMode("walkie_talkie_ops", "Field Ops Radio", "Tactical", VoiceCategory.CHARACTER_MEN, -1.4f, 0.97f, -2.0f, 4.8f, 0.38f, "Band-Limited", "Tactical comms bandpass voice."),
        VoiceMode("sportscaster_vintage", "Retro Sports Announcer", "Archive", VoiceCategory.CHARACTER_MEN, -1.8f, 0.96f, 3.5f, 2.5f, 0.25f, "Mid-Horn", "Classic mid-forward announcer."),

        // Female, Kid & FX
        VoiceMode("young_girl", "Young Girl", "Fun", VoiceCategory.FUN_FX, 5.5f, 1.18f, -3.0f, 3.5f, 0.06f, "Bright Higher", "Elevated higher-register tone."),
        VoiceMode("woman_soft", "Warm Woman", "Fun", VoiceCategory.FUN_FX, 4.0f, 1.12f, -2.0f, 2.0f, 0.05f, "Smooth Alto", "Natural conversational female shift."),
        VoiceMode("baby_silly", "Silly Baby / Kid", "Fun", VoiceCategory.FUN_FX, 8.5f, 1.28f, -5.0f, 4.0f, 0.08f, "Playful High", "High-pitched kid novelty voice."),
        VoiceMode("chipmunk_silly", "Chipmunk / Helium", "Silly", VoiceCategory.FUN_FX, 11.0f, 1.35f, -6.0f, 5.0f, 0.10f, "Ultra-High", "Extreme helium prank shift."),
        VoiceMode("monster_silly", "Giant Monster", "Silly", VoiceCategory.FUN_FX, -8.0f, 0.80f, 9.0f, -4.5f, 0.42f, "Sub Growl", "Heavy saturated bass monster."),
        VoiceMode("robot_silly", "Retro Robot", "Silly", VoiceCategory.FUN_FX, 0.0f, 1.00f, 1.0f, 2.5f, 0.35f, "Ring Mod", "Synthesized ring-modulated voice.")
    )
}
