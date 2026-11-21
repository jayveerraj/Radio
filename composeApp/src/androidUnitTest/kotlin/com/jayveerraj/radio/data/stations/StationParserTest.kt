package com.jayveerraj.radio.data.stations

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class StationParserTest {

    private fun station(id: String, language: String, streamUrl: String = "https://example.com/$id.m3u8") =
        """{"id":"$id","name":"Station $id","city":"Ahmedabad","language":"$language","streamUrl":"$streamUrl"}"""

    private fun document(vararg stations: String) = """{"stations":[${stations.joinToString(",")}]}"""

    @Test
    fun bundledStationListIsFullyValid() {
        val text = File("src/commonMain/composeResources/files/stations.json").readText()
        val stations = assertNotNull(parseStations(text), "stations.json could not be parsed")
        val entries = Regex("\"id\"\\s*:").findAll(text).count()
        assertEquals(entries, stations.size, "Every entry in stations.json must be a valid Hindi/Gujarati station")
    }

    @Test
    fun keepsOnlyHindiAndGujaratiStationsWithValidStreams() {
        val stations = parseStations(
            document(
                station("guj", "Gujarati, Hindi"),
                station("hin", "Hindi"),
                station("eng", "English"),
                station("bad-url", "Hindi", streamUrl = "ftp://example.com/stream"),
                station("guj", "Gujarati"),
            )
        )

        assertEquals(listOf("guj", "hin"), stations?.map { it.id })
    }

    @Test
    fun capsListAtMaxStations() {
        val many = (1..MAX_STATIONS + 5).map { station("s$it", "Hindi") }.toTypedArray()

        assertEquals(MAX_STATIONS, parseStations(document(*many))?.size)
    }

    @Test
    fun rejectsUnusableDocuments() {
        assertNull(parseStations("not json"))
        assertNull(parseStations(document()))
        assertNull(parseStations(document(station("eng", "English"))))
    }
}
