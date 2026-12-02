package com.botpa.turbophotos

import com.botpa.turbophotos.util.Orion
import com.botpa.turbophotos.util.Orion.compareToAlphanumeric
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class OrionUnitTest {

    @Test
    fun normalizeText_stripsDiacriticsAndLowercases() {
        assertEquals("camara rapida", Orion.normalizeText("Cámara Rápida"))
        assertEquals("你好世界", Orion.normalizeText("你好世界"))
    }

    @Test
    fun tokenizeText_splitsNonAlphanumericTokens() {
        assertEquals(listOf("cat", "photo", "2026"), Orion.tokenizeText("Cat_Photo-2026!"))
        assertTrue(Orion.tokenizeText("   ---   ").isEmpty())
    }

    @Test
    fun compareToAlphanumeric_ordersNumbersNaturally() {
        assertTrue("img2.jpg".compareToAlphanumeric("img10.jpg") < 0)
        assertTrue("IMG10.jpg".compareToAlphanumeric("img2.jpg") > 0)
        assertEquals(0, "Photo_01.png".compareToAlphanumeric("photo_01.png"))
        assertTrue("img1.jpg".compareToAlphanumeric("img01.jpg") < 0)
    }

    @Test
    fun formatSize_formatsKilobytesAndMegabytes() {
        assertEquals("0.5 KB", Orion.formatSize(500L, Locale.US))
        assertEquals("2.5 MB", Orion.formatSize(2_500_000L, Locale.US))
    }

    @Test
    fun loadJsonAndStringList_handlesValidAndInvalidInput() {
        val node = Orion.loadJson("""{"tag_name":"v2.2.0"}""")
        assertEquals("v2.2.0", node.get("tag_name").asText())

        assertEquals(0, Orion.loadJson("not-json").size())
        assertEquals(listOf("a", "b"), Orion.loadStringList("""["a","b"]"""))
        assertTrue(Orion.loadStringList("{}").isEmpty())
    }
}
