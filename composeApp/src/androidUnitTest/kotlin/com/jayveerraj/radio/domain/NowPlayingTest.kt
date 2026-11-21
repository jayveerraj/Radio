package com.jayveerraj.radio.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NowPlayingTest {

    @Test
    fun keepsRealSongTitles() {
        assertEquals(
            "PYAR HI PYAR - HAM AA GAYE PHIR",
            cleanNowPlaying("PYAR HI PYAR - HAM AA GAYE PHIR", "Hits Of Bollywood"),
        )
    }

    @Test
    fun removesStationNamePrefix() {
        assertEquals(
            "Legend Mukesh Special",
            cleanNowPlaying("Goldy Mukesh, Sangasar, Dholera - Legend Mukesh Special", "Goldy Mukesh"),
        )
    }

    @Test
    fun ignoresEmptyOrMeaninglessTitles() {
        assertNull(cleanNowPlaying(null, "Sabras Radio"))
        assertNull(cleanNowPlaying("", "Sabras Radio"))
        assertNull(cleanNowPlaying(" - ", "Sabras Radio"))
        assertNull(cleanNowPlaying("sabras radio", "Sabras Radio"))
    }
}
