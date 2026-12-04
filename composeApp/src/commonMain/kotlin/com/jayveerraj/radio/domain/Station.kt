package com.jayveerraj.radio.domain

data class Station(
    val id: String,
    val name: String,
    val city: String,
    val language: String,
    val streamUrl: String,
    /** File name of a logo built into the app (files/logos/), or null. */
    val logo: String?,
) {
    val subtitle: String get() = "$city · $language"
}
