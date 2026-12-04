package com.jayveerraj.radio.data.stations

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StationParserTest {

    private fun station(
        id: String,
        language: String,
        streamUrl: String = "https://example.com/$id.m3u8",
        logo: String? = null,
    ) = """{"id":"$id","name":"Station $id","city":"Ahmedabad","language":"$language","streamUrl":"$streamUrl"""" +
        (logo?.let { ""","logo":"$it"""" } ?: "") + "}"

    private fun document(vararg stations: String) = """{"stations":[${stations.joinToString(",")}]}"""

    @Test
    fun bundledStationListIsFullyValid() {
        val text = File("src/commonMain/composeResources/files/stations.json").readText()
        val stations = assertNotNull(parseStations(text), "stations.json could not be parsed")
        val entries = Regex("\"id\"\\s*:").findAll(text).count()
        assertEquals(entries, stations.size, "Every entry in stations.json must be a valid Hindi/Gujarati station")
        val logoEntries = Regex("\"logo\"\\s*:").findAll(text).count()
        assertEquals(logoEntries, stations.count { it.logo != null }, "Every logo in stations.json must be a .webp file name")
        stations.mapNotNull { it.logo }.forEach { logo ->
            assertTrue(File("src/commonMain/composeResources/files/logos/$logo").isFile, "Missing logo file $logo")
        }
    }

    @Test
    fun keepsOnlyHindiAndGujaratiStationsWithHttpsStreams() {
        val stations = parseStations(
            document(
                station("guj", "Gujarati, Hindi"),
                station("hin", "Hindi"),
                station("eng", "English"),
                station("bad-url", "Hindi", streamUrl = "ftp://example.com/stream"),
                station("plain-http", "Hindi", streamUrl = "http://example.com/stream"),
                station("guj", "Gujarati"),
            )
        )

        assertEquals(listOf("guj", "hin"), stations?.map { it.id })
    }

    @Test
    fun keepsOnlyBundledLogoFileNames() {
        val stations = parseStations(
            document(
                station("ok", "Hindi", logo = "ok.webp"),
                station("web", "Hindi", logo = "https://example.com/logo.webp"),
                station("path", "Hindi", logo = "../font/x.webp"),
            )
        )

        assertEquals(listOf("ok.webp", null, null), stations?.map { it.logo })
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
