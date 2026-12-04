package com.jayveerraj.radio.playback

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession

private const val ANDROID_AUTO = "com.google.android.projection.gearhead"
private const val PLAY_STORE = "com.android.vending"

/**
 * Decides which apps may connect to the player. Allowed: this app, the system (notification, lock
 * screen, Bluetooth, car head units), Android Auto installed from the Play Store, and apps the user
 * has given notification access (such as a smartwatch app). Other installed apps can't see what is
 * playing or control it.
 */
@OptIn(UnstableApi::class)
internal fun MediaSession.ControllerInfo.isAllowed(context: Context): Boolean {
    if (isTrusted) return true
    // Before Android 9 the calling app can't be identified, so the lock screen and Bluetooth
    // controls would be refused along with everyone else.
    if (uid < 0) return packageName == MediaSession.ControllerInfo.LEGACY_CONTROLLER_PACKAGE_NAME
    if (uid == Process.myUid() || uid == Process.SYSTEM_UID) return true
    val pm = context.packageManager
    val packages = pm.getPackagesForUid(uid) ?: return false
    // The caller must actually own the package it claims to be.
    val candidates = if (packageName in packages) listOf(packageName) else packages.toList()
    return candidates.any { isSystemApp(pm, it) || isAndroidAuto(pm, it) }
}

private fun isSystemApp(pm: PackageManager, packageName: String): Boolean {
    val flags = try {
        pm.getApplicationInfo(packageName, 0).flags
    } catch (e: PackageManager.NameNotFoundException) {
        return false
    }
    return flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
}

// Only the real Android Auto from the Play Store, not a sideloaded app using its name.
private fun isAndroidAuto(pm: PackageManager, packageName: String): Boolean {
    if (packageName != ANDROID_AUTO) return false
    return try {
        val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            pm.getInstallSourceInfo(packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            pm.getInstallerPackageName(packageName)
        }
        installer == PLAY_STORE
    } catch (e: Exception) {
        false
    }
}
