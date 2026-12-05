package com.wangzan101.mika.dante

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.core.app.NotificationCompat
import com.wangzan101.mika.MikaApp
import com.wangzan101.mika.R
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Dante: "Despertador Dante". Una alarma diaria a la hora elegida: suena música (audio elegido o el tono de alarma
 * del sistema) subiendo el volumen poco a poco y después Dante saluda en voz alta con la hora y una frase motivadora.
 * Versión mínima: un solo horario diario; se reprograma al dispararse y al reiniciar el teléfono.
 */
object DanteWakeUp {
    const val ACTION_FIRE = "com.dante1k.dante.WAKE_FIRE"
    const val ACTION_STOP = "com.dante1k.dante.WAKE_STOP"
    private const val REQUEST = 0xDA30

    fun reschedule(context: Context) {
        val s = DanteSettings.get(context)
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val pi = firePending(context)
        am.cancel(pi)
        if (!s.wakeEnabled) return
        val at = nextTrigger(s.wakeHour, s.wakeMinute, System.currentTimeMillis())
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
        runCatching {
            if (canExact) {
                am.setAlarmClock(AlarmManager.AlarmClockInfo(at, launchPending(context)), pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        }.onFailure { Log.w("DanteWake", "Could not schedule wake-up", it) }
    }

    /** Próxima vez que toca (hoy si aún no ha pasado, si no mañana). */
    fun nextTrigger(hour: Int, minute: Int, now: Long): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (c.timeInMillis <= now) c.add(Calendar.DAY_OF_YEAR, 1)
        return c.timeInMillis
    }

    /** El saludo hablado: hora actual + una frase motivadora que cambia cada día. */
    fun greeting(context: Context, now: Calendar = Calendar.getInstance()): String {
        val name = DanteSettings.get(context).assistantName
        val h = now.get(Calendar.HOUR_OF_DAY)
        val m = now.get(Calendar.MINUTE)
        val es = context.danteText("es", "en") == "es"
        val day = now.get(Calendar.DAY_OF_YEAR)
        return if (es) {
            val saludo = when (h) { in 5..11 -> "Buenos días"; in 12..19 -> "Buenas tardes"; else -> "Buenas noches" }
            val hora = if (m == 0) "Son las $h en punto" else "Son las $h y $m"
            "$saludo. Soy $name. $hora. ${LINES_ES[day % LINES_ES.size]}"
        } else {
            val hi = when (h) { in 5..11 -> "Good morning"; in 12..19 -> "Good afternoon"; else -> "Good evening" }
            "$hi. This is $name. It's ${String.format(Locale.US, "%d:%02d", h, m)}. ${LINES_EN[day % LINES_EN.size]}"
        }
    }

    private val LINES_ES = listOf(
        "Hoy basta con dar el primer paso; el resto viene solo.",
        "Una tarea importante antes del mediodía y el día ya es suyo.",
        "La constancia gana a la motivación. Vamos a por ello.",
        "Lo difícil primero; lo demás parecerá fácil.",
        "Un buen día empieza con agua, luz y un plan sencillo.",
        "Pequeños avances diarios, grandes resultados.",
        "Hoy es un buen día para terminar algo pendiente.",
    )
    private val LINES_EN = listOf(
        "Today, the first step is enough; the rest follows.",
        "One important task before noon and the day is yours.",
        "Consistency beats motivation. Let's go.",
        "Hard things first; everything else will feel easy.",
        "Small daily progress, big results.",
    )

    private fun firePending(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, REQUEST, Intent(context, DanteWakeReceiver::class.java).setAction(ACTION_FIRE),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    internal fun launchPending(context: Context): PendingIntent {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: Intent()
        return PendingIntent.getActivity(context, REQUEST + 1, launch, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}

/** Recibe la alarma (y el reinicio del teléfono) y arranca el servicio que hace sonar el despertador. */
class DanteWakeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            DanteWakeUp.ACTION_FIRE -> {
                runCatching {
                    context.startForegroundService(Intent(context, DanteWakeService::class.java).setAction(DanteWakeUp.ACTION_FIRE))
                }.onFailure { Log.w("DanteWake", "Could not start wake service", it) }
                DanteWakeUp.reschedule(context)
            }
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> DanteWakeUp.reschedule(context)
        }
    }
}

/** Servicio en primer plano: música (~25 s, volumen creciente) y luego el saludo hablado. */
class DanteWakeService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var player: MediaPlayer? = null
    private var tts: TextToSpeech? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == DanteWakeUp.ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val n = notification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, n)
        }
        scope.launch {
            runCatching { playMusic() }.onFailure { Log.w("DanteWake", "music failed", it) }
            runCatching { speakGreeting() }.onFailure { Log.w("DanteWake", "greeting failed", it) }
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private suspend fun playMusic() {
        val s = DanteSettings.get(this)
        val uri = s.wakeAudioUri?.let(Uri::parse)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return
        val mp = MediaPlayer()
        player = mp
        mp.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
        val ok = runCatching { mp.setDataSource(this, uri); mp.isLooping = true; mp.prepare() }.isSuccess ||
            runCatching {
                // El audio elegido ya no está accesible: usar el tono del sistema
                mp.reset()
                mp.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
                mp.setDataSource(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)); mp.isLooping = true; mp.prepare()
            }.isSuccess
        if (!ok) return
        mp.setVolume(0.1f, 0.1f)
        mp.start()
        // Subida suave de volumen durante ~25 s
        val steps = 25
        for (i in 1..steps) {
            if (player == null) return
            val v = (0.1f + 0.9f * i / steps).coerceAtMost(1f)
            mp.setVolume(v, v)
            delay(1000)
        }
        // Bajada rápida antes de hablar
        for (i in 5 downTo 1) {
            mp.setVolume(i / 10f, i / 10f)
            delay(200)
        }
        releasePlayer()
    }

    private suspend fun speakGreeting() {
        val text = DanteWakeUp.greeting(this)
        val app = application as? MikaApp
        // Primero la voz configurada en la app (mismo camino que "leer en voz alta"); si no hay voz configurada, la del sistema.
        val usedApp = app != null && app.voiceSettings.state.value.enabled && runCatching {
            withTimeoutOrNull(60_000) { app.speak(text); true } ?: false
        }.getOrDefault(false)
        if (usedApp) {
            delay(500)
            withTimeoutOrNull(60_000) { app!!.voicePlayer.state.collectUntilIdle() }
            return
        }
        speakWithSystemTts(text)
    }

    private suspend fun kotlinx.coroutines.flow.StateFlow<com.wangzan101.mika.voice.VoicePlayback>.collectUntilIdle() {
        while (value is com.wangzan101.mika.voice.VoicePlayback.Playing || value is com.wangzan101.mika.voice.VoicePlayback.Loading) delay(300)
    }

    private suspend fun speakWithSystemTts(text: String) {
        val done = kotlinx.coroutines.CompletableDeferred<Unit>()
        val engine = TextToSpeech(this) { status ->
            val t = tts
            if (status != TextToSpeech.SUCCESS || t == null) {
                done.complete(Unit)
                return@TextToSpeech
            }
            val lang = if (danteText("es", "en") == "es") Locale.forLanguageTag("es-ES") else Locale.getDefault()
            t.language = lang
            t.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { done.complete(Unit) }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) { done.complete(Unit) }
            })
            t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "dante-wake")
        }
        tts = engine
        withTimeoutOrNull(45_000) { done.await() }
    }

    private fun releasePlayer() {
        player?.let { runCatching { it.stop() }; runCatching { it.release() } }
        player = null
    }

    override fun onDestroy() {
        releasePlayer()
        tts?.let { runCatching { it.stop() }; runCatching { it.shutdown() } }
        tts = null
        scope.cancel()
        super.onDestroy()
    }

    private fun notification(): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        if (nm != null && nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(NotificationChannel(CHANNEL, danteText("Despertador Dante", "Dante wake-up"), NotificationManager.IMPORTANCE_HIGH))
        }
        val stop = PendingIntent.getService(
            this, 1, Intent(this, DanteWakeService::class.java).setAction(DanteWakeUp.ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(danteText("Despertador Dante", "Dante wake-up"))
            .setContentText(DanteWakeUp.greeting(this))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .setContentIntent(DanteWakeUp.launchPending(this))
            .addAction(0, danteText("Detener", "Stop"), stop)
            .build()
    }

    private companion object {
        const val CHANNEL = "dante_wake"
        const val NOTIFICATION_ID = 0xDA31
    }
}
