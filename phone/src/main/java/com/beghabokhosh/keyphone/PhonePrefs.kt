package com.beghabokhosh.keyphone

import android.content.Context
import android.content.SharedPreferences

/**
 * Shared preferences for the phone app (settings screen ↔ demo ↔ IME).
 * Names echo the reference APKs' settings areas: feedback (sound/vibrate),
 * layout (language/orientation), appearance (key scale/background) and
 * FontsType's font style.
 */
object PhonePrefs {

    const val FILE = "phone_settings"

    const val SOUND_ON = "sound_on"
    const val SOUND_VOL = "sound_vol"      // 0..100
    const val VIBRATE_ON = "vibrate_on"
    const val VIBRATE_MS = "vibrate_ms"    // 5..40
    const val LANG = "lang"                // "en" | "fa"
    const val ORIENTATION = "orientation"  // "auto" | "portrait" | "landscape"
    const val FONT = "font"                // FontStyles index
    const val KEY_SCALE = "key_scale"      // 85..115 (percent)
    const val BG_PATH = "bg_path"          // custom keyboard background image
    const val WIZARD_DONE = "wizard_done"

    fun get(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun vibrate(context: Context) {
        if (!get(context).getBoolean(VIBRATE_ON, true)) return
        val ms = get(context).getInt(VIBRATE_MS, 8).toLong()
        try {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        android.os.VibrationEffect.createOneShot(ms, android.os.VibrationEffect.DEFAULT_AMPLITUDE),
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(ms)
                }
            }
        } catch (_: Exception) {
            // ignore — vibration is best-effort
        }
    }
}
