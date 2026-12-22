package io.github.brunogonzalezlla.faro.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/**
 * Android 10+ only lets an app bring itself to the front from the background if it may
 * "display over other apps". Faro needs that to appear when an iPhone starts sending.
 */
fun hasOverlayPermission(ctx: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || Settings.canDrawOverlays(ctx)

/** Some TV builds (e.g. Xiaomi) have no screen to grant it; then it can only be granted over ADB. */
fun canRequestOverlayPermission(ctx: Context): Boolean =
    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))
        .resolveActivity(ctx.packageManager) != null

/** Opens the system screen for the permission; some TV builds lack it, then app info. */
fun openOverlayPermissionSettings(ctx: Context) {
    val pkg = Uri.parse("package:${ctx.packageName}")
    try {
        ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
