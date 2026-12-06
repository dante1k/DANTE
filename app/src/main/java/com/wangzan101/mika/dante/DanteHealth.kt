package com.wangzan101.mika.dante

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.wangzan101.mika.R
import java.util.concurrent.TimeUnit

/** Una lectura del estado del teléfono. */
data class PhoneHealth(val batteryPercent: Int?, val charging: Boolean, val freeStoragePercent: Int?) {
    val batteryLow: Boolean get() = batteryPercent != null && !charging && batteryPercent <= DanteSettings.BATTERY_LOW_PERCENT
    val storageLow: Boolean get() = freeStoragePercent != null && freeStoragePercent < DanteSettings.STORAGE_LOW_PERCENT
}

/**
 * Dante: alertas de salud del teléfono. Un trabajo periódico de WorkManager (cada 30 min) lee batería y almacenamiento
 * y avisa con una notificación cuando la batería está baja (≤15 %, sin cargar) o queda menos del 10 % de espacio libre.
 * Cada aviso se manda una vez hasta que la situación se resuelve (se carga / se libera espacio).
 */
object DanteHealth {
    private const val WORK = "dante-health"
    private const val CHANNEL = "dante_health"
    private const val ID_BATTERY = 0xDA01
    private const val ID_STORAGE = 0xDA02

    fun schedule(context: Context) {
        val wm = WorkManager.getInstance(context)
        if (DanteSettings.get(context).healthAlerts) {
            val req = PeriodicWorkRequestBuilder<DanteHealthWorker>(30, TimeUnit.MINUTES).build()
            wm.enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.KEEP, req)
        } else {
            wm.cancelUniqueWork(WORK)
        }
    }

    /** Comprobar ahora (botón en Ajustes). */
    fun checkNow(context: Context) {
        WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<DanteHealthWorker>().build())
    }

    fun read(context: Context): PhoneHealth {
        val battery = ContextCompat.registerReceiver(context, null, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED)
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val plugged = battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else null
        val charging = plugged != 0 || status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val free = runCatching {
            val st = StatFs(Environment.getDataDirectory().path)
            if (st.totalBytes > 0) (st.availableBytes * 100 / st.totalBytes).toInt() else null
        }.getOrNull()
        return PhoneHealth(percent, charging, free)
    }

    /** Lee el estado y manda los avisos que correspondan. */
    fun evaluate(context: Context) {
        val s = DanteSettings.get(context)
        if (!s.healthAlerts) return
        val h = read(context)
        val name = s.assistantName
        if (s.batteryAlert && h.batteryLow) {
            if (!s.batteryNotified) {
                notify(
                    context, ID_BATTERY,
                    context.danteText("$name: batería baja", "$name: battery low"),
                    context.danteText(
                        "Queda un ${h.batteryPercent} % de batería y no está cargando. Le sugiero conectarlo o activar el ahorro de energía.",
                        "Battery is at ${h.batteryPercent}% and not charging. I suggest plugging in or turning on battery saver.",
                    ),
                )
                s.batteryNotified = true
            }
        } else if (h.charging || (h.batteryPercent ?: 0) > DanteSettings.BATTERY_LOW_PERCENT + 5) {
            s.batteryNotified = false
        }
        if (s.storageAlert && h.storageLow) {
            if (!s.storageNotified) {
                notify(
                    context, ID_STORAGE,
                    context.danteText("$name: almacenamiento casi lleno", "$name: storage almost full"),
                    context.danteText(
                        "Solo queda un ${h.freeStoragePercent} % de espacio libre. Conviene borrar archivos grandes, caché o apps que no use.",
                        "Only ${h.freeStoragePercent}% of storage is free. Consider removing large files, cache or unused apps.",
                    ),
                )
                s.storageNotified = true
            }
        } else if ((h.freeStoragePercent ?: 100) >= DanteSettings.STORAGE_LOW_PERCENT + 2) {
            s.storageNotified = false
        }
    }

    private fun notify(context: Context, id: Int, title: String, text: String) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, context.danteText("Salud del teléfono", "Phone health"), NotificationManager.IMPORTANCE_DEFAULT),
            )
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(context, id, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .apply { open?.let { setContentIntent(it) } }
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(id, n) }
    }
}

class DanteHealthWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        runCatching { DanteHealth.evaluate(applicationContext) }
        return Result.success()
    }
}
