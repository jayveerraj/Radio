package com.jayveerraj.radio.app.utils

import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.dark_mode
import com.jayveerraj.radio.resources.light_mode
import com.jayveerraj.radio.resources.system_default
import org.jetbrains.compose.resources.StringResource

enum class Theme(val title: StringResource) {
    SYSTEM_DEFAULT(Res.string.system_default),
    LIGHT_MODE(Res.string.light_mode),
    DARK_MODE(Res.string.dark_mode)
}

const val DATA_STORE_FILE_NAME = "setting.preferences_pb"

/** Sent to every server instead of Android's default, which includes the phone model and build. */
const val USER_AGENT = "Radio/1.0 (Linux; Android)"