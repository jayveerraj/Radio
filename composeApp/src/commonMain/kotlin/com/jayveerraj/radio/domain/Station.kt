package com.jayveerraj.radio.domain

data class Station(
    val id: String,
    val name: String,
    val city: String,
    val language: String,
    val streamUrl: String,
    val logoUrl: String?,
) {
    val subtitle: String get() = "$city · $language"
}
