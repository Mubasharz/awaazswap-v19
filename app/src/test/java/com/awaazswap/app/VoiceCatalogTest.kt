package com.awaazswap.app

import com.awaazswap.app.data.VoiceCatalog
import com.awaazswap.app.data.VoiceCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceCatalogTest {
    @Test
    fun catalogHas36VoicesAndUniqueIds() {
        assertEquals(36, VoiceCatalog.modes.size)
        val ids = VoiceCatalog.modes.map { it.id }.toSet()
        assertEquals(36, ids.size)
        val maleCount = VoiceCatalog.modes.count { it.category != VoiceCategory.FUN_FX }
        assertTrue(maleCount >= 28)
    }
}
