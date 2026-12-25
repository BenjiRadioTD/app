package com.example

import com.example.data.NowPlayingMetadataFetcher
import com.example.data.RadioScheduleRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NowPlayingMetadataFetcherTest {

    @Test
    fun extractStreamTitle_parsesStandardIcyBlock() {
        val raw = "StreamTitle='José José - El Triste';StreamUrl='';\u0000\u0000"
        assertEquals("José José - El Triste", NowPlayingMetadataFetcher.extractStreamTitle(raw))
    }

    @Test
    fun extractStreamTitle_returnsNullWhenEmptyOrMissing() {
        assertNull(NowPlayingMetadataFetcher.extractStreamTitle("StreamTitle='';"))
        assertNull(NowPlayingMetadataFetcher.extractStreamTitle("OtherHeader='value';"))
    }

    @Test
    fun parseArtistAndTitle_handlesStandardAndUnicodeSeparators() {
        val (artist1, title1) = NowPlayingMetadataFetcher.parseArtistAndTitle("Juan Gabriel - Querida")
        assertEquals("Juan Gabriel", artist1)
        assertEquals("Querida", title1)

        val (artist2, title2) = NowPlayingMetadataFetcher.parseArtistAndTitle("Soda Stereo – De Música Ligera")
        assertEquals("Soda Stereo", artist2)
        assertEquals("De Música Ligera", title2)

        val (artist3, title3) = NowPlayingMetadataFetcher.parseArtistAndTitle("Solo Clásicos En Vivo")
        assertEquals("", artist3)
        assertEquals("Solo Clásicos En Vivo", title3)
    }

    @Test
    fun isValidHttpUrl_acceptsHttpAndHttpsOnly() {
        assertTrue(NowPlayingMetadataFetcher.isValidHttpUrl("https://stream.benjiradio.com/live"))
        assertTrue(NowPlayingMetadataFetcher.isValidHttpUrl("http://192.168.1.10:8000/stream"))
        assertFalse(NowPlayingMetadataFetcher.isValidHttpUrl(""))
        assertFalse(NowPlayingMetadataFetcher.isValidHttpUrl("ftp://example.com/stream"))
        assertFalse(NowPlayingMetadataFetcher.isValidHttpUrl("invalid-stream-url"))
        assertTrue(NowPlayingMetadataFetcher.isValidHttpUrl(com.example.data.RadioConfig.DEFAULT_STREAM_URL))
        assertEquals("https://stream.zeno.fm/w2fyww9lyfetv", com.example.data.RadioConfig.DEFAULT_STREAM_URL)
    }

    @Test
    fun scheduleCoversAll24Hours() {
        for (hour in 0..23) {
            val matches = RadioScheduleRepository.dailyPrograms.filter { it.isActiveAt(hour) }
            assertEquals("Expected exactly one program at hour $hour", 1, matches.size)
        }
    }
}
