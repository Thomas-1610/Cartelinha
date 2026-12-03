package com.example.cartelinha

import com.example.cartelinha.data.model.ContraceptiveConfig
import com.example.cartelinha.data.model.SchemeType
import com.example.cartelinha.data.model.SlotType
import com.example.cartelinha.domain.CycleCalculator
import com.example.cartelinha.domain.ReminderKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class CycleCalculatorTest {

    private val anchor = LocalDate.of(2026, 1, 1)

    private fun config(
        scheme: SchemeType,
        pack: Int,
        active: Int,
        pause: Int,
        interval: Int = 1
    ) = ContraceptiveConfig(
        methodId = "test",
        customName = "Teste",
        schemeType = scheme,
        packSize = pack,
        activeCount = active,
        pauseDays = pause,
        doseIntervalDays = interval,
        cycleAnchorEpochDay = anchor.toEpochDay(),
        reminderMinutesOfDay = 21 * 60,
        remindersEnabled = true,
        createdAtMillis = 0,
        updatedAtMillis = 0
    )

    @Test
    fun pill21_thenSevenDayBreak_thenNextPack() {
        val cfg = config(SchemeType.PACK, pack = 21, active = 21, pause = 7)
        assertEquals(28, cfg.cycleLength)
        val day1 = CycleCalculator.dayInfo(cfg, anchor)
        val day21 = CycleCalculator.dayInfo(cfg, anchor.plusDays(20))
        val day22 = CycleCalculator.dayInfo(cfg, anchor.plusDays(21))
        val day28 = CycleCalculator.dayInfo(cfg, anchor.plusDays(27))
        val day29 = CycleCalculator.dayInfo(cfg, anchor.plusDays(28))

        assertEquals(SlotType.ACTIVE_PILL, day1.slotType)
        assertEquals(1, day1.pillNumber)
        assertEquals(SlotType.ACTIVE_PILL, day21.slotType)
        assertEquals(21, day21.pillNumber)
        assertEquals(SlotType.PAUSE, day22.slotType)
        assertEquals(SlotType.PAUSE, day28.slotType)
        assertEquals(SlotType.ACTIVE_PILL, day29.slotType)
        assertEquals(1, day29.pillNumber)
        assertEquals(1, day29.cycleIndex)
    }

    @Test
    fun pill28_with21ActiveAnd7Placebo_hasNoExternalBreak() {
        val cfg = config(SchemeType.PACK, pack = 28, active = 21, pause = 0)
        assertEquals(28, cfg.cycleLength)
        val day22 = CycleCalculator.dayInfo(cfg, anchor.plusDays(21))
        val day28 = CycleCalculator.dayInfo(cfg, anchor.plusDays(27))
        val day29 = CycleCalculator.dayInfo(cfg, anchor.plusDays(28))
        assertEquals(SlotType.PLACEBO_PILL, day22.slotType)
        assertEquals(22, day22.pillNumber)
        assertEquals(SlotType.PLACEBO_PILL, day28.slotType)
        assertEquals(SlotType.ACTIVE_PILL, day29.slotType)
        assertEquals(1, day29.pillNumber)
    }

    @Test
    fun pill24plus4_placebosStayInsideThePack() {
        val cfg = config(SchemeType.PACK, pack = 28, active = 24, pause = 0)
        val day24 = CycleCalculator.dayInfo(cfg, anchor.plusDays(23))
        val day25 = CycleCalculator.dayInfo(cfg, anchor.plusDays(24))
        assertTrue(day24.isActivePill)
        assertEquals(24, day24.pillNumber)
        assertEquals(SlotType.PLACEBO_PILL, day25.slotType)
        assertEquals(4, cfg.placeboCount)
    }

    @Test
    fun quarterlyInjection_isOneDoseEvery91Days() {
        val cfg = config(SchemeType.PERIODIC, pack = 1, active = 1, pause = 0, interval = 91)
        assertEquals(91, cfg.cycleLength)
        assertTrue(CycleCalculator.dayInfo(cfg, anchor).isDoseDay)
        assertEquals(SlotType.INTERVAL, CycleCalculator.dayInfo(cfg, anchor.plusDays(1)).slotType)
        assertEquals(SlotType.INTERVAL, CycleCalculator.dayInfo(cfg, anchor.plusDays(90)).slotType)
        assertTrue(CycleCalculator.dayInfo(cfg, anchor.plusDays(91)).isDoseDay)
        assertEquals(1, CycleCalculator.dayInfo(cfg, anchor.plusDays(91)).cycleIndex)
    }

    @Test
    fun patch_isThreeWeeklyChangesThenSevenDaysOff() {
        val cfg = config(SchemeType.PERIODIC, pack = 3, active = 3, pause = 7, interval = 7)
        assertEquals(28, cfg.cycleLength)
        listOf(0L, 7L, 14L).forEach { offset ->
            assertTrue(
                "dia ${offset + 1} deveria ser troca",
                CycleCalculator.dayInfo(cfg, anchor.plusDays(offset)).isDoseDay
            )
        }
        assertEquals(SlotType.INTERVAL, CycleCalculator.dayInfo(cfg, anchor.plusDays(15)).slotType)
        assertEquals(SlotType.PAUSE, CycleCalculator.dayInfo(cfg, anchor.plusDays(21)).slotType)
        assertEquals(SlotType.PAUSE, CycleCalculator.dayInfo(cfg, anchor.plusDays(27)).slotType)
        assertTrue(CycleCalculator.dayInfo(cfg, anchor.plusDays(28)).isDoseDay)
    }

    @Test
    fun ring_stays21DaysThen7DaysOut() {
        val cfg = config(SchemeType.PERIODIC, pack = 1, active = 1, pause = 7, interval = 21)
        assertEquals(28, cfg.cycleLength)
        assertTrue(CycleCalculator.dayInfo(cfg, anchor).isDoseDay)
        assertEquals(SlotType.INTERVAL, CycleCalculator.dayInfo(cfg, anchor.plusDays(20)).slotType)
        assertEquals(SlotType.PAUSE, CycleCalculator.dayInfo(cfg, anchor.plusDays(21)).slotType)
        assertTrue(CycleCalculator.dayInfo(cfg, anchor.plusDays(28)).isDoseDay)
    }

    @Test
    fun periodicMilestone_doesNotCallTheDayAfterADoseTheNextDose() {
        val cfg = config(SchemeType.PERIODIC, pack = 1, active = 1, pause = 7, interval = 21)
        val milestones = CycleCalculator.upcomingMilestones(cfg, anchor, 6)
        assertFalse(milestones.any { it.date == anchor.plusDays(1) && it.label == "Próxima dose" })
        assertTrue(milestones.any { it.label == "Início da pausa" && it.date == anchor.plusDays(21) })
        assertTrue(milestones.any { it.label == "Próxima dose" && it.date == anchor.plusDays(28) })
    }

    @Test
    fun calendarLeadingDays_startOnMondayThursdayAndSunday() {
        assertTrue(CycleCalculator.leadingDatesOfMonth(LocalDate.of(2026, 6, 1)).isEmpty())
        assertEquals(
            listOf(LocalDate.of(2026, 9, 28), LocalDate.of(2026, 9, 29), LocalDate.of(2026, 9, 30)),
            CycleCalculator.leadingDatesOfMonth(LocalDate.of(2026, 10, 1))
        )
        assertEquals(
            LocalDate.of(2026, 1, 26),
            CycleCalculator.leadingDatesOfMonth(LocalDate.of(2026, 2, 1)).first()
        )
        assertEquals(6, CycleCalculator.leadingDatesOfMonth(LocalDate.of(2026, 2, 1)).size)
    }

    @Test
    fun reminderBeforeAnchor_waitsForTheStartDate() {
        val start = LocalDate.of(2026, 12, 26)
        val cfg = config(SchemeType.PACK, pack = 21, active = 21, pause = 7)
            .copy(cycleAnchorEpochDay = start.toEpochDay())
        val today = LocalDate.of(2026, 12, 21)

        val occasion = CycleCalculator.nextReminderOccasion(cfg, today)
        assertEquals(start, occasion?.date)
        assertEquals(ReminderKind.TAKE, occasion?.kind)
        for (offset in 1L..4L) {
            assertEquals(start, CycleCalculator.nextReminderOccasion(cfg, today.plusDays(offset))?.date)
        }
    }

    @Test
    fun pauseReminder_countsDaysUntilTheNextPack() {
        val cfg = config(SchemeType.PACK, pack = 21, active = 21, pause = 7)
        val firstPause = anchor.plusDays(21)
        val lastPause = anchor.plusDays(27)
        val nextPack = anchor.plusDays(28)

        val first = CycleCalculator.nextReminderOccasion(cfg, firstPause)
        assertEquals(firstPause, first?.date)
        assertEquals(ReminderKind.PAUSE, first?.kind)
        assertEquals(7, first?.daysUntilNextPack)
        assertEquals(1, CycleCalculator.daysUntilNextPack(cfg, lastPause))
        assertEquals(ReminderKind.TAKE, CycleCalculator.nextReminderOccasion(cfg, nextPack)?.kind)
        assertEquals(
            "Faltam 5 dias para começar a próxima cartela.",
            CycleCalculator.pauseReminderText(cfg, 5)
        )
        assertEquals(
            "Falta 1 dia para começar a próxima cartela.",
            CycleCalculator.pauseReminderText(cfg, 1)
        )
    }

    @Test
    fun intervalDay_skipsUntilPauseOrDose() {
        val cfg = config(SchemeType.PERIODIC, pack = 1, active = 1, pause = 7, interval = 21)
        val duringWear = anchor.plusDays(1)
        val firstPause = anchor.plusDays(21)
        val occasion = CycleCalculator.nextReminderOccasion(cfg, duringWear)
        assertEquals(firstPause, occasion?.date)
        assertEquals(ReminderKind.PAUSE, occasion?.kind)
        assertEquals(7, occasion?.daysUntilNextPack)
        assertEquals(
            "Faltam 7 dias para retomar o uso.",
            CycleCalculator.pauseReminderText(cfg, 7)
        )
    }

    @Test
    fun partnerLateCheck_waitsFiveMinutes_andKeepsPauseOnTheClock() {
        val cfg = config(SchemeType.PACK, pack = 21, active = 21, pause = 7)
            .copy(reminderMinutesOfDay = 15 * 60)
        val doseDay = anchor
        val before = LocalDateTime.of(doseDay, java.time.LocalTime.of(15, 3))
        val woman = CycleCalculator.nextReminderTrigger(cfg, before, partnerLateCheck = false)
        val man = CycleCalculator.nextReminderTrigger(cfg, before, partnerLateCheck = true)
        assertEquals(LocalDateTime.of(doseDay.plusDays(1), java.time.LocalTime.of(15, 0)), woman?.at)
        assertEquals(LocalDateTime.of(doseDay, java.time.LocalTime.of(15, 5)), man?.at)

        val justAfterGrace = LocalDateTime.of(doseDay, java.time.LocalTime.of(15, 6))
        val manNext = CycleCalculator.nextReminderTrigger(cfg, justAfterGrace, partnerLateCheck = true)
        assertEquals(LocalDateTime.of(doseDay.plusDays(1), java.time.LocalTime.of(15, 5)), manNext?.at)

        val firstPause = anchor.plusDays(21)
        val pauseMorning = LocalDateTime.of(firstPause, java.time.LocalTime.of(9, 0))
        val manPause = CycleCalculator.nextReminderTrigger(cfg, pauseMorning, partnerLateCheck = true)
        assertEquals(LocalDateTime.of(firstPause, java.time.LocalTime.of(15, 0)), manPause?.at)
        assertEquals(ReminderKind.PAUSE, manPause?.occasion?.kind)
    }

    @Test
    fun placeboDay_stillRemindsToTake() {
        val cfg = config(SchemeType.PACK, pack = 28, active = 21, pause = 0)
        val placebo = anchor.plusDays(21)
        val occasion = CycleCalculator.nextReminderOccasion(cfg, placebo)
        assertEquals(placebo, occasion?.date)
        assertEquals(ReminderKind.TAKE, occasion?.kind)
    }

    @Test
    fun protection_firstDaysOnTime_keepsTheLowReference() {
        val cfg = pillAtEight()
        val day3 = anchor.plusDays(2)
        val logs = mapOf(onTime(anchor), onTime(anchor.plusDays(1)))
        val estimate = CycleCalculator.protectionEstimate(
            cfg,
            LocalDateTime.of(day3, LocalTime.of(7, 0)),
            logs
        )
        assertEquals(CycleCalculator.ProtectionPhase.ON_TRACK, estimate.phase)
        assertFalse(estimate.showDetails)
        assertEquals(0.3 * 21 / 365.0, estimate.chancePercent, 0.00001)
        assertEquals("0,02%", CycleCalculator.formatChancePercent(estimate.chancePercent))
    }

    @Test
    fun protection_insideGrace_countsDownWithoutRaisingTheChance() {
        val cfg = pillAtEight()
        val day4 = anchor.plusDays(3)
        val logs = (0L..2L).associate { onTime(anchor.plusDays(it)) }
        val estimate = CycleCalculator.protectionEstimate(
            cfg,
            LocalDateTime.of(day4, LocalTime.of(9, 0)),
            logs
        )
        assertEquals(CycleCalculator.ProtectionPhase.GRACE, estimate.phase)
        assertTrue(estimate.urgent)
        assertEquals(11 * 60L, estimate.graceMinutesLeft)
        assertEquals(0, estimate.missedInCycle)
        assertEquals(0.3 * 21 / 365.0, estimate.chancePercent, 0.00001)
    }

    @Test
    fun protection_afterSafeWindow_asksForSevenCondomDays() {
        val cfg = pillAtEight()
        val day4 = anchor.plusDays(3)
        val logs = (0L..2L).associate { onTime(anchor.plusDays(it)) }
        val estimate = CycleCalculator.protectionEstimate(
            cfg,
            LocalDateTime.of(day4, LocalTime.of(21, 0)),
            logs
        )
        assertEquals(CycleCalculator.ProtectionPhase.LAPSED, estimate.phase)
        assertTrue(estimate.urgent)
        assertTrue(estimate.backupStartsNow)
        assertEquals(7, estimate.backupDays)
        assertEquals(day4.plusDays(6), estimate.backupEnds)
        assertEquals(1, estimate.missedInCycle)
        val baseline = 0.3 * 21 / 365.0
        val perMiss = 7.0 * 7 / 365.0
        assertEquals(baseline + perMiss, estimate.chancePercent, 0.00001)
        assertEquals("0,15%", CycleCalculator.formatChancePercent(estimate.chancePercent))
    }

    @Test
    fun protection_lateTakeKeepsTheCondomWindowWithoutTheRedAlert() {
        val cfg = pillAtEight()
        val day4 = anchor.plusDays(3)
        val logs = (0L..2L).associate { onTime(anchor.plusDays(it)) } +
            (day4.toEpochDay() to CycleCalculator.DoseLog(
                CycleCalculator.RecordStatusLite.TAKEN,
                LocalDateTime.of(day4, LocalTime.of(21, 0))
            ))
        val estimate = CycleCalculator.protectionEstimate(
            cfg,
            LocalDateTime.of(day4, LocalTime.of(21, 30)),
            logs
        )
        assertEquals(CycleCalculator.ProtectionPhase.LAPSED, estimate.phase)
        assertFalse(estimate.urgent)
        assertTrue(estimate.showDetails)
        assertEquals(day4.plusDays(6), estimate.backupEnds)
    }

    @Test
    fun protection_everyMissedCalendarDayRaisesTheChance() {
        val cfg = pillAtEight()
        val days = (0L..3L).map { anchor.plusDays(it) }
        val logs = days.associate { day ->
            day.toEpochDay() to CycleCalculator.DoseLog(CycleCalculator.RecordStatusLite.MISSED, null)
        }
        val estimate = CycleCalculator.protectionEstimate(
            cfg,
            LocalDateTime.of(anchor, LocalTime.of(7, 0)),
            logs
        )
        val baseline = 0.3 * 21 / 365.0
        val perMiss = 7.0 * 7 / 365.0
        assertEquals(4, estimate.missedInCycle)
        assertEquals(days, estimate.missedDays)
        assertEquals(baseline + 4 * perMiss, estimate.chancePercent, 0.00001)
        assertEquals(days.last().plusDays(6), estimate.backupEnds)
    }

    @Test
    fun protection_minipillLapsesAfterThreeHours() {
        val cfg = config(SchemeType.CONTINUOUS, pack = 28, active = 28, pause = 0)
            .copy(methodId = "minipill", reminderMinutesOfDay = 8 * 60)
        val estimate = CycleCalculator.protectionEstimate(
            cfg,
            LocalDateTime.of(anchor, LocalTime.of(12, 0)),
            emptyMap()
        )
        assertEquals(CycleCalculator.ProtectionPhase.LAPSED, estimate.phase)
        assertEquals(2, estimate.backupDays)
        assertEquals(anchor.plusDays(1), estimate.backupEnds)
    }

    @Test
    fun protection_placeboDayDoesNotCountAsAMiss() {
        val cfg = config(SchemeType.PACK, pack = 28, active = 21, pause = 0)
            .copy(reminderMinutesOfDay = 8 * 60)
        val placebo = anchor.plusDays(21)
        val logs = (0L..20L).associate { onTime(anchor.plusDays(it)) }
        val estimate = CycleCalculator.protectionEstimate(
            cfg,
            LocalDateTime.of(placebo, LocalTime.of(21, 0)),
            logs
        )
        assertEquals(CycleCalculator.ProtectionPhase.ON_TRACK, estimate.phase)
        assertEquals(0, estimate.missedInCycle)
        assertFalse(estimate.showDetails)
    }

    private fun pillAtEight() = config(SchemeType.PACK, pack = 21, active = 21, pause = 7)
        .copy(reminderMinutesOfDay = 8 * 60)

    private fun onTime(day: LocalDate) = day.toEpochDay() to CycleCalculator.DoseLog(
        CycleCalculator.RecordStatusLite.TAKEN,
        LocalDateTime.of(day, LocalTime.of(8, 5))
    )

    @Test
    fun dayBeforeAnchor_isOutsideTheCycle() {
        val cfg = config(SchemeType.PACK, pack = 21, active = 21, pause = 7)
        val info = CycleCalculator.dayInfo(cfg, anchor.minusDays(1))
        assertEquals(SlotType.NONE, info.slotType)
        assertEquals(-1, info.cycleIndex)
    }
}
