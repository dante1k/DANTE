package com.wangzan101.mika.dante

import android.Manifest
import android.app.AlarmManager
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.wangzan101.mika.ui.components.ButtonKind
import com.wangzan101.mika.ui.components.ButtonSize
import com.wangzan101.mika.ui.components.FooterNote
import com.wangzan101.mika.ui.components.GroupCard
import com.wangzan101.mika.ui.components.GroupLabel
import com.wangzan101.mika.ui.components.ListRow
import com.wangzan101.mika.ui.components.MikaButton
import com.wangzan101.mika.ui.components.MikaSwitch
import com.wangzan101.mika.ui.components.MikaTextField
import com.wangzan101.mika.ui.components.PageScaffold
import com.wangzan101.mika.ui.components.RowChevron
import com.wangzan101.mika.ui.components.RowValue
import com.wangzan101.mika.ui.theme.MikaIcons
import java.util.Locale

/**
 * Ajustes › Dante: nombre del asistente, alertas del teléfono, modo susurro / silencio y despertador.
 * Textos en español si la app está en español; en inglés en los demás idiomas.
 */
@Composable
fun DanteSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = remember(context) { DanteSettings.get(context) }
    fun t(es: String, en: String) = context.danteText(es, en)

    var name by remember { mutableStateOf(s.assistantName) }
    var health by remember { mutableStateOf(s.healthAlerts) }
    var battery by remember { mutableStateOf(s.batteryAlert) }
    var storage by remember { mutableStateOf(s.storageAlert) }
    var whisper by remember { mutableStateOf(s.whisper) }
    var silentText by remember { mutableStateOf(s.silentAsText) }
    var wake by remember { mutableStateOf(s.wakeEnabled) }
    var hour by remember { mutableStateOf(s.wakeHour) }
    var minute by remember { mutableStateOf(s.wakeMinute) }
    var audio by remember { mutableStateOf(s.wakeAudioUri) }
    var reading by remember { mutableStateOf<PhoneHealth?>(null) }

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun askNotifications() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    val pickAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            s.wakeAudioUri = uri.toString()
            audio = uri.toString()
        }
    }

    PageScaffold(t("Dante", "Dante"), onBack) {
        // --- Nombre ---
        GroupLabel(t("Nombre del asistente", "Assistant name"))
        MikaTextField(
            value = name,
            onValueChange = { v ->
                name = v.take(DanteSettings.MAX_NAME)
                s.assistantName = name
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(DanteSettings.DEFAULT_NAME) },
        )
        FooterNote(
            t(
                "Así se presenta en las respuestas y avisos. Si una personalidad tiene apodo propio, se usa ese.",
                "How it introduces itself in replies and alerts. A persona's own nickname takes precedence.",
            ),
        )
        Spacer(Modifier.height(8.dp))

        // --- Salud del teléfono ---
        GroupLabel(t("Salud del teléfono", "Phone health"))
        GroupCard {
            ListRow(MikaIcons.Bell, t("Alertas del teléfono", "Phone alerts"), first = true) {
                MikaSwitch(health, { v ->
                    health = v; s.healthAlerts = v
                    if (v) askNotifications()
                    DanteHealth.schedule(context)
                })
            }
            ListRow(null, t("Batería baja (≤${DanteSettings.BATTERY_LOW_PERCENT} %, sin cargar)", "Low battery (≤${DanteSettings.BATTERY_LOW_PERCENT}%, not charging)")) {
                MikaSwitch(battery, { v -> battery = v; s.batteryAlert = v }, enabled = health)
            }
            ListRow(null, t("Almacenamiento casi lleno (<${DanteSettings.STORAGE_LOW_PERCENT} % libre)", "Storage almost full (<${DanteSettings.STORAGE_LOW_PERCENT}% free)")) {
                MikaSwitch(storage, { v -> storage = v; s.storageAlert = v }, enabled = health)
            }
            ListRow(null, t("Comprobar ahora", "Check now"), onClick = {
                reading = DanteHealth.read(context)
                s.batteryNotified = false
                s.storageNotified = false
                DanteHealth.checkNow(context)
            }) {
                reading?.let { r ->
                    val b = r.batteryPercent?.let { "$it %" } ?: "?"
                    val f = r.freeStoragePercent?.let { "$it %" } ?: "?"
                    RowValue(t("Batería $b · Libre $f", "Battery $b · Free $f"))
                }
            }
        }
        FooterNote(t("Se comprueba en segundo plano cada 30 minutos.", "Checked in the background every 30 minutes."))

        // --- Voz ---
        GroupLabel(t("Voz", "Voice"))
        GroupCard {
            ListRow(
                MikaIcons.Moon, t("Modo susurro", "Whisper mode"),
                subtitle = t("Voz baja y más lenta, respuestas cortas", "Quiet, slower voice and short replies"), first = true,
            ) {
                MikaSwitch(whisper, { v -> whisper = v; s.whisper = v })
            }
            ListRow(
                null, t("En silencio, responder por texto", "When silenced, reply as text"),
                subtitle = t(
                    "Con el teléfono en silencio o vibración, la respuesta llega como notificación en vez de voz",
                    "With the phone on silent or vibrate, replies arrive as a notification instead of voice",
                ),
            ) {
                MikaSwitch(silentText, { v ->
                    silentText = v; s.silentAsText = v
                    if (v) askNotifications()
                })
            }
        }

        // --- Despertador ---
        GroupLabel(t("Despertador Dante", "Dante wake-up"))
        GroupCard {
            ListRow(MikaIcons.Clock, t("Activar despertador", "Enable wake-up"), first = true) {
                MikaSwitch(wake, { v ->
                    wake = v; s.wakeEnabled = v
                    if (v) {
                        askNotifications()
                        val am = context.getSystemService(AlarmManager::class.java)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && am != null && !am.canScheduleExactAlarms()) {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            }
                        }
                    }
                    DanteWakeUp.reschedule(context)
                })
            }
            ListRow(null, t("Hora", "Time"), onClick = {
                TimePickerDialog(context, { _, h, m ->
                    hour = h; minute = m
                    s.wakeHour = h; s.wakeMinute = m
                    DanteWakeUp.reschedule(context)
                }, hour, minute, true).show()
            }) {
                RowValue(String.format(Locale.ROOT, "%02d:%02d", hour, minute))
                RowChevron()
            }
            ListRow(null, t("Música", "Music"), onClick = { pickAudio.launch(arrayOf("audio/*")) }) {
                RowValue(if (audio == null) t("Tono de alarma", "Alarm tone") else t("Audio elegido", "Chosen audio"))
                RowChevron()
            }
            if (audio != null) {
                ListRow(null, t("Usar tono de alarma del sistema", "Use system alarm tone"), onClick = {
                    s.wakeAudioUri = null
                    audio = null
                })
            }
        }
        FooterNote(
            t(
                "Suena la música unos 25 segundos subiendo el volumen y luego $name le saluda con la hora y una frase motivadora.",
                "Music plays for about 25 seconds with rising volume, then $name greets you with the time and a motivational line.",
            ),
        )
        MikaButton(
            t("Probar ahora", "Try now"),
            onClick = {
                runCatching {
                    context.startForegroundService(
                        Intent(context, DanteWakeService::class.java).setAction(DanteWakeUp.ACTION_FIRE),
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            kind = ButtonKind.Secondary,
            size = ButtonSize.Medium,
        )
    }
}
