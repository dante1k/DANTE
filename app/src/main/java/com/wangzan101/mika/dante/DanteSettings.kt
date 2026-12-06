package com.wangzan101.mika.dante

import android.content.Context
import android.content.SharedPreferences

/**
 * Ajustes propios de Dante (nombre del asistente, alertas del teléfono, modo susurro, modo silencio,
 * despertador). Se guardan en un archivo de preferencias aparte ("dante") para no tocar los ajustes heredados de Mika.
 */
class DanteSettings(private val prefs: SharedPreferences) {

    /** Nombre con el que el asistente se presenta. Vacío = [DEFAULT_NAME]. */
    var assistantName: String
        get() = prefs.getString(KEY_NAME, null)?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_NAME
        set(v) = prefs.edit().putString(KEY_NAME, v.trim().take(MAX_NAME)).apply()

    var healthAlerts: Boolean
        get() = prefs.getBoolean(KEY_HEALTH, true)
        set(v) = prefs.edit().putBoolean(KEY_HEALTH, v).apply()

    var batteryAlert: Boolean
        get() = prefs.getBoolean(KEY_BATTERY, true)
        set(v) = prefs.edit().putBoolean(KEY_BATTERY, v).apply()

    var storageAlert: Boolean
        get() = prefs.getBoolean(KEY_STORAGE, true)
        set(v) = prefs.edit().putBoolean(KEY_STORAGE, v).apply()

    /** Modo susurro: voz más baja y lenta, respuestas cortas. */
    var whisper: Boolean
        get() = prefs.getBoolean(KEY_WHISPER, false)
        set(v) = prefs.edit().putBoolean(KEY_WHISPER, v).apply()

    /** Con el teléfono en silencio/vibración, responder por texto (notificación) en vez de voz. */
    var silentAsText: Boolean
        get() = prefs.getBoolean(KEY_SILENT_TEXT, true)
        set(v) = prefs.edit().putBoolean(KEY_SILENT_TEXT, v).apply()

    var wakeEnabled: Boolean
        get() = prefs.getBoolean(KEY_WAKE, false)
        set(v) = prefs.edit().putBoolean(KEY_WAKE, v).apply()

    var wakeHour: Int
        get() = prefs.getInt(KEY_WAKE_H, 7)
        set(v) = prefs.edit().putInt(KEY_WAKE_H, v.coerceIn(0, 23)).apply()

    var wakeMinute: Int
        get() = prefs.getInt(KEY_WAKE_M, 0)
        set(v) = prefs.edit().putInt(KEY_WAKE_M, v.coerceIn(0, 59)).apply()

    /** Audio elegido por el usuario (content:// con permiso persistente); null = tono de alarma del sistema. */
    var wakeAudioUri: String?
        get() = prefs.getString(KEY_WAKE_AUDIO, null)
        set(v) = prefs.edit().putString(KEY_WAKE_AUDIO, v).apply()

    // Estado interno de las alertas (para no repetir el mismo aviso)
    var batteryNotified: Boolean
        get() = prefs.getBoolean(KEY_BATTERY_SENT, false)
        set(v) = prefs.edit().putBoolean(KEY_BATTERY_SENT, v).apply()

    var storageNotified: Boolean
        get() = prefs.getBoolean(KEY_STORAGE_SENT, false)
        set(v) = prefs.edit().putBoolean(KEY_STORAGE_SENT, v).apply()

    companion object {
        const val DEFAULT_NAME = "Dante"
        const val MAX_NAME = 16
        const val BATTERY_LOW_PERCENT = 15
        const val STORAGE_LOW_PERCENT = 10
        private const val PREFS = "dante"
        private const val KEY_NAME = "assistant_name"
        private const val KEY_HEALTH = "health_alerts"
        private const val KEY_BATTERY = "health_battery"
        private const val KEY_STORAGE = "health_storage"
        private const val KEY_WHISPER = "whisper"
        private const val KEY_SILENT_TEXT = "silent_as_text"
        private const val KEY_WAKE = "wake_enabled"
        private const val KEY_WAKE_H = "wake_hour"
        private const val KEY_WAKE_M = "wake_minute"
        private const val KEY_WAKE_AUDIO = "wake_audio"
        private const val KEY_BATTERY_SENT = "battery_notified"
        private const val KEY_STORAGE_SENT = "storage_notified"

        fun get(context: Context): DanteSettings =
            DanteSettings(context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE))
    }
}

/** Textos de las pantallas de Dante: español si la app está en español, inglés en los demás idiomas. */
internal fun Context.danteText(es: String, en: String): String {
    val lang = resources.configuration.locales.takeIf { it.size() > 0 }?.get(0)?.language
    return if (lang == "es") es else en
}
