package com.botpa.turbophotos

import com.botpa.turbophotos.gallery.StoragePairs
import com.botpa.turbophotos.gallery.data.Album
import com.botpa.turbophotos.gallery.data.Item
import com.botpa.turbophotos.gallery.data.SortDirection
import com.botpa.turbophotos.gallery.data.SortMethod
import com.botpa.turbophotos.gallery.search.SearchHelper
import com.botpa.turbophotos.gallery.search.SearchMethod
import com.botpa.turbophotos.util.Orion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SearchAndDefaultsTest {

    @Test
    fun storagePairs_keepExpectedDefaults() {
        assertEquals(true, StoragePairs.APP_UPDATE_CHECK.default)
        assertEquals(SortMethod.Date.name, StoragePairs.LIBRARY_SORT_METHOD.default)
        assertEquals(SortDirection.Descending.name, StoragePairs.LIBRARY_SORT_DIRECTION.default)
        assertEquals(SearchMethod.ContainsWords.name, StoragePairs.ALBUM_SEARCH_METHOD.default)
    }

    @Test
    fun filterAlbumTextAndWords_matchesItemNamesWithoutMetadata() {
        val album = Album("Camera")
        val photo = Item(
            file = File("/sdcard/DCIM/Camera/sunset_beach_01.jpg"),
            album = album,
            lastModified = 1700000000L,
            mimeType = "image/jpeg",
            size = 1024L,
            isTrashed = false,
            isFavourite = false
        )
        val video = Item(
            file = File("/sdcard/DCIM/Camera/city_night.mp4"),
            album = album,
            lastModified = 1700000100L,
            mimeType = "video/mp4",
            size = 2048L,
            isTrashed = false,
            isFavourite = true
        )
        album.items.addAll(listOf(photo, video))

        val textMatches = SearchHelper.filterAlbumText(Orion.normalizeText("sunset"), album)
        assertEquals(listOf("sunset_beach_01.jpg"), textMatches.map { it.name })

        val wordMatches = SearchHelper.filterAlbumWords(
            Orion.normalizeText("city"),
            Orion.tokenizeText("city"),
            album
        )
        assertEquals(listOf("city_night.mp4"), wordMatches.map { it.name })
        assertTrue(video.isVideo)
    }
}
