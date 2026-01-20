package com.JKpockets.dailywallpapers

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import android.provider.Settings
import java.security.MessageDigest
import java.time.LocalDate
import java.time.ZoneOffset

object DailyWallpaper {

    fun setToday(context: Context) {
        val assetManager = context.assets
        val files = assetManager.list("daily_wallpapers")?.sorted() ?: return
        if (files.isEmpty()) return

        val deviceId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: return

        // Calendar-tied date (UTC so midnight is consistent)
        val today = LocalDate.now(ZoneOffset.UTC).toString() // YYYY-MM-DD

        val index = deterministicIndex(
            seed = "$deviceId|$today",
            size = files.size
        )

        val fileName = files[index]

        assetManager.open("daily_wallpapers/$fileName").use { input ->
            val bitmap = BitmapFactory.decodeStream(input)
            WallpaperManager.getInstance(context).setBitmap(bitmap)
        }
    }

    private fun deterministicIndex(seed: String, size: Int): Int {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(seed.toByteArray(Charsets.UTF_8))

        // Take first 8 bytes → positive Long → modulo
        var value = 0L
        for (i in 0 until 8) {
            value = (value shl 8) or (digest[i].toLong() and 0xff)
        }
        return (value and Long.MAX_VALUE % size).toInt()
    }
}
