package com.wangzan101.mika.dante

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.wangzan101.mika.R

/**
 * Dante: decide cómo se dice una respuesta en voz alta.
 * - Teléfono en silencio o vibración (y la opción activada): no se habla, se muestra como notificación.
 * - Modo susurro: volumen bajo, voz algo más lenta y solo las primeras frases.
 */
object DanteVoiceMode {
    sealed interface Plan {
        data class Voice(val text: String, val volume: Float, val speedScale: Float) : Plan
        data class AsText(val text: String) : Plan
    }

    const val WHISPER_VOLUME = 0.35f
    const val WHISPER_SPEED = 0.85f
    const val WHISPER_MAX_CHARS = 220
    private const val CHANNEL = "dante_replies"
    private const val NOTIFICATION_ID = 0xDA27

    fun plan(context: Context, text: String): Plan {
        val (whisper, silentAsText) = runCatching {
            val s = DanteSettings.get(context)
            s.whisper to s.silentAsText
        }.getOrDefault(false to false)
        if (silentAsText && isSilenced(context)) return Plan.AsText(text)
        return if (whisper) Plan.Voice(shorten(text), WHISPER_VOLUME, WHISPER_SPEED) else Plan.Voice(text, 1f, 1f)
    }

    /** Silencio o vibración según el modo de timbre del sistema. */
    fun isSilenced(context: Context): Boolean = runCatching {
        val am = context.getSystemService(AudioManager::class.java) ?: return false
        am.ringerMode != AudioManager.RINGER_MODE_NORMAL
    }.getOrDefault(false)

    /** Las primeras frases hasta [max] caracteres, cortando en un final de frase si se puede. */
    fun shorten(text: String, max: Int = WHISPER_MAX_CHARS): String {
        val t = text.trim()
        if (t.length <= max) return t
        val cut = t.substring(0, max)
        val end = cut.lastIndexOfAny(charArrayOf('.', '!', '?', '。', '！', '？', '\n'))
        return if (end >= max / 3) cut.substring(0, end + 1).trim() else cut.trimEnd() + "…"
    }

    /** Muestra la respuesta como notificación (para cuando el teléfono está en silencio). */
    fun notifyText(context: Context, text: String) {
        ensureChannel(context)
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val name = DanteSettings.get(context).assistantName
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(context, NOTIFICATION_ID, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(name)
            .setContentText(text.take(120))
            .setStyle(NotificationCompat.BigTextStyle().bigText(text.take(2000)))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setSilent(true)
            .setAutoCancel(true)
            .apply { open?.let { setContentIntent(it) } }
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, n) }
    }

    private fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL) != null) return
        val title = context.danteText("Respuestas en silencio", "Silent replies")
        nm.createNotificationChannel(NotificationChannel(CHANNEL, title, NotificationManager.IMPORTANCE_DEFAULT))
    }
}
