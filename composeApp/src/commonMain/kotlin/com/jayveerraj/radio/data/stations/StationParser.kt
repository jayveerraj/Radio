package com.jayveerraj.radio.data.stations

import com.jayveerraj.radio.domain.Station
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

const val MAX_STATIONS = 50

private val allowedLanguages = listOf("gujarati", "hindi")

// A file name in files/logos/ inside the app; logos are never downloaded.
private val logoFileName = Regex("[a-z0-9][a-z0-9._-]*\\.webp")

@Serializable
private data class StationListDto(
    val stations: List<StationDto> = emptyList(),
)

@Serializable
private data class StationDto(
    val id: String = "",
    val name: String = "",
    val city: String = "",
    val language: String = "",
    val streamUrl: String = "",
    val logo: String? = null,
)

private val stationJson = Json { ignoreUnknownKeys = true }

/**
 * Parses a stations.json document. Only Hindi/Gujarati stations with an https
 * stream are kept, capped at [MAX_STATIONS]. Returns null when the document is
 * unusable so callers can fall back to another source.
 */
fun parseStations(text: String): List<Station>? {
    val dto = runCatching { stationJson.decodeFromString<StationListDto>(text) }.getOrNull()
        ?: return null
    val stations = dto.stations
        .asSequence()
        .filter { it.id.isNotBlank() && it.name.isNotBlank() }
        .filter { it.streamUrl.trim().startsWith("https://") }
        .filter { station ->
            val language = station.language.lowercase()
            allowedLanguages.any { it in language }
        }
        .distinctBy { it.id }
        .take(MAX_STATIONS)
        .map {
            Station(
                id = it.id.trim(),
                name = it.name.trim(),
                city = it.city.trim(),
                language = it.language.trim(),
                streamUrl = it.streamUrl.trim(),
                logo = it.logo?.trim()?.takeIf { name -> logoFileName.matches(name) },
            )
        }
        .toList()
    return stations.ifEmpty { null }
}
