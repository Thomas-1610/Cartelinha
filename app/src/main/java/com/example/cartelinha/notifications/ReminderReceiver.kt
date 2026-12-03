package com.example.cartelinha.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.cartelinha.CartelinhaApp
import com.example.cartelinha.data.model.RecordStatus
import com.example.cartelinha.domain.CycleCalculator
import com.example.cartelinha.domain.ReminderKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Disparado pelo AlarmManager: lembrete diário, repetição, snooze ou marco do ciclo. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(ReminderScheduler.EXTRA_TYPE) ?: return
        val app = context.applicationContext as CartelinhaApp
        val pending = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (type) {
                    ReminderScheduler.TYPE_DAILY -> {
                        deliverScheduledReminder(context, app, intent)
                        app.container.reminderScheduler.scheduleDailyReminder()
                    }
                    ReminderScheduler.TYPE_REPEAT -> deliverTakeRepeat(context, app, intent)
                    ReminderScheduler.TYPE_SNOOZE -> {
                        NotificationHelper.postDailyReminder(context, partnerMode = false)
                        app.container.reminderScheduler.scheduleDailyReminder()
                    }
                    ReminderScheduler.TYPE_MILESTONE -> {
                        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Evento do ciclo"
                        val text = intent.getStringExtra(ReminderScheduler.EXTRA_TEXT) ?: ""
                        NotificationHelper.postMilestone(context, title, text)
                    }
                }
            } catch (e: Exception) {
                Log.e("ReminderReceiver", "Falha ao processar alarme $type", e)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun deliverScheduledReminder(context: Context, app: CartelinhaApp, intent: Intent) {
        val settings = app.container.settingsRepository.settings.first()
        val cfg = app.container.cycleRepository.getConfig()
        val today = LocalDate.now()
        val day = occasionDay(intent, today)
        val occasion = cfg?.let { CycleCalculator.nextReminderOccasion(it, day) }
        if (cfg == null || occasion == null || occasion.date != day) {
            if (!settings.isWomanProfile) NotificationHelper.cancelPartnerPending(context)
            return
        }
        when (occasion.kind) {
            ReminderKind.PAUSE -> {
                if (day != today) return
                NotificationHelper.cancelPartnerPending(context)
                NotificationHelper.postPauseReminder(
                    context,
                    CycleCalculator.pauseReminderText(cfg, occasion.daysUntilNextPack)
                )
            }
            ReminderKind.TAKE -> {
                if (!settings.isWomanProfile) {
                    if (doseStillOpen(app, day)) {
                        NotificationHelper.postPartnerPending(context, settings.linkedPartnerName)
                    } else {
                        NotificationHelper.cancelPartnerPending(context)
                    }
                } else if (day == today && doseStillOpen(app, day)) {
                    NotificationHelper.postDailyReminder(context, partnerMode = false)
                    app.container.reminderScheduler.scheduleTakeRepeat(day.toEpochDay())
                } else {
                    app.container.reminderScheduler.stopTakeRepeats()
                }
            }
        }
    }

    private suspend fun deliverTakeRepeat(context: Context, app: CartelinhaApp, intent: Intent) {
        val settings = app.container.settingsRepository.settings.first()
        val day = occasionDay(intent, LocalDate.now())
        if (!settings.isWomanProfile || !shouldRepeatTake(app, day)) {
            app.container.reminderScheduler.stopTakeRepeats()
            return
        }
        NotificationHelper.postDailyReminder(context, partnerMode = false)
        app.container.reminderScheduler.scheduleTakeRepeat(day.toEpochDay())
    }

    private fun occasionDay(intent: Intent, fallback: LocalDate): LocalDate {
        val epoch = intent.getLongExtra(ReminderScheduler.EXTRA_DAY, fallback.toEpochDay())
        return LocalDate.ofEpochDay(epoch)
    }

    /** Repete só no dia da dose, depois do horário, enquanto a tomada não foi registrada. */
    private suspend fun shouldRepeatTake(app: CartelinhaApp, day: LocalDate): Boolean {
        if (day != LocalDate.now()) return false
        if (!doseStillOpen(app, day)) return false
        val cfg = app.container.cycleRepository.getConfig() ?: return false
        val minutes = cfg.reminderMinutesOfDay.coerceIn(0, 23 * 60 + 59)
        val start = LocalDateTime.of(day, LocalTime.of(minutes / 60, minutes % 60))
        return !LocalDateTime.now().isBefore(start)
    }

    private suspend fun doseStillOpen(app: CartelinhaApp, day: LocalDate): Boolean {
        val cfg = app.container.cycleRepository.getConfig() ?: return false
        val info = CycleCalculator.dayInfo(cfg, day)
        if (!info.isDoseDay && !info.isPlacebo) return false
        val record = app.container.cycleRepository.getRecord(day.toEpochDay())
        return record?.status != RecordStatus.TAKEN
    }
}
