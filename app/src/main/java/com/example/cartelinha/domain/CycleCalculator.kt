package com.example.cartelinha.domain

import com.example.cartelinha.data.model.ContraceptiveConfig
import com.example.cartelinha.data.model.SchemeType
import com.example.cartelinha.data.model.SlotType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/** Informação de um dia dentro do ciclo contraceptivo. */
data class DayInfo(
    val date: LocalDate,
    /** Dia dentro do ciclo (1..cycleLength). */
    val cycleDay: Int,
    /** Número do ciclo desde a âncora (0 = ciclo atual). */
    val cycleIndex: Int,
    val slotType: SlotType,
    /** Número do comprimido (1..packSize) quando aplicável. */
    val pillNumber: Int?,
    val isActivePill: Boolean,
    val isPlacebo: Boolean,
    val isPause: Boolean,
    val isDoseDay: Boolean
)

/** Um marco futuro do ciclo (término de cartela, início/fim de pausa etc.). */
data class Milestone(
    val date: LocalDate,
    val label: String,
    val description: String
)

/** O que o lembrete do horário configurado deve dizer naquele dia. */
enum class ReminderKind {
    /** Dia de tomar o comprimido, o placebo ou aplicar a dose. */
    TAKE,
    /** Dia de pausa: avisa quantos dias faltam para a próxima cartela. */
    PAUSE
}

/**
 * Próximo dia em que o alarme do horário configurado deve tocar.
 * Dias antes da âncora e dias de intervalo não geram ocasião.
 */
data class ReminderOccasion(
    val date: LocalDate,
    val kind: ReminderKind,
    /** Distância até o primeiro dia da próxima cartela. Só vale em [ReminderKind.PAUSE]. */
    val daysUntilNextPack: Int = 0
)

/** Quando o alarme toca, e a qual dia do ciclo ele se refere. */
data class ReminderTrigger(
    val occasion: ReminderOccasion,
    val at: LocalDateTime
)

/** Progresso do ciclo/cartela atual. */
data class CycleProgress(
    val totalPillDays: Int,
    val takenCount: Int,
    val missedCount: Int,
    val pendingCount: Int,
    val elapsedPillDays: Int,
    val cycleEndDate: LocalDate?,
    val daysRemainingInCycle: Int
)

/**
 * Motor de cálculo do ciclo contraceptivo.
 * Funções puras — não acessa banco nem Android framework.
 */
object CycleCalculator {

    fun dayInfo(config: ContraceptiveConfig, date: LocalDate): DayInfo {
        val anchor = LocalDate.ofEpochDay(config.cycleAnchorEpochDay)
        if (date.isBefore(anchor)) {
            return DayInfo(
                date = date, cycleDay = 0, cycleIndex = -1,
                slotType = SlotType.NONE, pillNumber = null,
                isActivePill = false, isPlacebo = false, isPause = false, isDoseDay = false
            )
        }
        val offset = ChronoUnit.DAYS.between(anchor, date).toInt()
        val cycleLength = config.cycleLength
        val cycleIndex = Math.floorDiv(offset, cycleLength)
        val posInCycle = Math.floorMod(offset, cycleLength) + 1 // 1..cycleLength

        return when (config.schemeType) {
            SchemeType.PACK, SchemeType.CONTINUOUS -> packDayInfo(config, date, posInCycle, cycleIndex)
            SchemeType.PERIODIC -> periodicDayInfo(config, date, posInCycle, cycleIndex)
        }
    }

    private fun packDayInfo(
        config: ContraceptiveConfig,
        date: LocalDate,
        pos: Int,
        cycleIndex: Int
    ): DayInfo {
        val isContinuous = config.schemeType == SchemeType.CONTINUOUS
        val packSize = config.packSize.coerceAtLeast(1)
        val active = config.activeCount.coerceIn(0, packSize)
        val pause = if (isContinuous) 0 else config.pauseDays.coerceAtLeast(0)

        // Posição dentro da cartela (1..packSize) e depois pausa.
        return when {
            pos <= packSize -> {
                val isActive = pos <= active
                DayInfo(
                    date = date,
                    cycleDay = pos,
                    cycleIndex = cycleIndex,
                    slotType = if (isActive) SlotType.ACTIVE_PILL else SlotType.PLACEBO_PILL,
                    pillNumber = pos,
                    isActivePill = isActive,
                    isPlacebo = !isActive,
                    isPause = false,
                    isDoseDay = isActive
                )
            }
            else -> {
                // Dia de pausa
                val pauseDay = pos - packSize
                DayInfo(
                    date = date,
                    cycleDay = pos,
                    cycleIndex = cycleIndex,
                    slotType = SlotType.PAUSE,
                    pillNumber = null,
                    isActivePill = false,
                    isPlacebo = false,
                    isPause = true,
                    isDoseDay = false
                ).let { it }
            }
        }
    }

    private fun periodicDayInfo(
        config: ContraceptiveConfig,
        date: LocalDate,
        pos: Int,
        cycleIndex: Int
    ): DayInfo {
        val doses = config.packSize.coerceAtLeast(1)
        val gap = config.doseIntervalDays.coerceAtLeast(1)
        val wearDays = doses * gap
        val isPause = pos > wearDays
        val doseIndex = if (!isPause && (pos - 1) % gap == 0) (pos - 1) / gap + 1 else null
        val isDose = doseIndex != null
        return DayInfo(
            date = date,
            cycleDay = pos,
            cycleIndex = cycleIndex,
            slotType = when {
                isPause -> SlotType.PAUSE
                isDose -> SlotType.ACTIVE_PILL
                else -> SlotType.INTERVAL
            },
            pillNumber = doseIndex,
            isActivePill = isDose,
            isPlacebo = false,
            isPause = isPause,
            isDoseDay = isDose
        )
    }

    /**
     * Próximo lembrete a partir de [fromInclusive].
     * Antes da data de início não há lembrete. No dia de pausa o lembrete continua,
     * com a contagem até a cartela seguinte. Dia de intervalo não lembra.
     */
    fun nextReminderOccasion(config: ContraceptiveConfig, fromInclusive: LocalDate): ReminderOccasion? {
        val horizon = fromInclusive.plusDays(400)
        var date = fromInclusive
        while (!date.isAfter(horizon)) {
            occasionOn(config, date)?.let { return it }
            date = date.plusDays(1)
        }
        return null
    }

    /**
     * Instante do próximo alarme.
     * No celular do homem, o aviso de tomada espera [lateMinutes] depois do horário dela.
     * Pausa continua no horário configurado.
     */
    fun nextReminderTrigger(
        config: ContraceptiveConfig,
        now: LocalDateTime,
        partnerLateCheck: Boolean,
        lateMinutes: Int = 5
    ): ReminderTrigger? {
        val minutes = config.reminderMinutesOfDay.coerceIn(0, 23 * 60 + 59)
        val time = LocalTime.of(minutes / 60, minutes % 60)
        var cursor = now.toLocalDate()
        val horizon = cursor.plusDays(400)
        while (!cursor.isAfter(horizon)) {
            val occasion = nextReminderOccasion(config, cursor) ?: return null
            var trigger = LocalDateTime.of(occasion.date, time)
            if (partnerLateCheck && occasion.kind == ReminderKind.TAKE) {
                trigger = trigger.plusMinutes(lateMinutes.toLong())
            }
            if (trigger.isAfter(now)) return ReminderTrigger(occasion, trigger)
            cursor = occasion.date.plusDays(1)
        }
        return null
    }

    private fun occasionOn(config: ContraceptiveConfig, date: LocalDate): ReminderOccasion? {
        val anchor = LocalDate.ofEpochDay(config.cycleAnchorEpochDay)
        if (date.isBefore(anchor)) return null
        val info = dayInfo(config, date)
        return when {
            info.isPause -> ReminderOccasion(
                date = date,
                kind = ReminderKind.PAUSE,
                daysUntilNextPack = daysUntilNextPack(config, date)
            )
            info.isDoseDay || info.isPlacebo -> ReminderOccasion(date, ReminderKind.TAKE)
            else -> null
        }
    }

    /** Dias entre [today] e o primeiro dia seguinte que não é pausa. */
    fun daysUntilNextPack(config: ContraceptiveConfig, today: LocalDate): Int {
        val anchor = LocalDate.ofEpochDay(config.cycleAnchorEpochDay)
        var date = today.plusDays(1)
        val limit = today.plusDays(400)
        while (!date.isAfter(limit)) {
            val info = dayInfo(config, date)
            if (!date.isBefore(anchor) && info.cycleIndex >= 0 && !info.isPause && info.slotType != SlotType.NONE) {
                return ChronoUnit.DAYS.between(today, date).toInt()
            }
            date = date.plusDays(1)
        }
        return 0
    }

    /** Texto do lembrete de pausa, no mesmo horário da tomada. */
    fun pauseReminderText(config: ContraceptiveConfig, daysUntilNextPack: Int): String {
        val days = daysUntilNextPack.coerceAtLeast(0)
        val prefix = when (days) {
            0 -> return "A próxima cartela começa hoje."
            1 -> "Falta 1 dia"
            else -> "Faltam $days dias"
        }
        val target = when (config.schemeType) {
            SchemeType.PERIODIC -> "para retomar o uso."
            else -> "para começar a próxima cartela."
        }
        return "$prefix $target"
    }

    /** Próximos marcos a partir de uma data (inclusive). */
    fun upcomingMilestones(config: ContraceptiveConfig, from: LocalDate, maxCount: Int = 6): List<Milestone> {
        val result = mutableListOf<Milestone>()
        val anchor = LocalDate.ofEpochDay(config.cycleAnchorEpochDay)
        val cycleLength = config.cycleLength
        val packSize = config.packSize.coerceAtLeast(1)
        val active = config.activeCount.coerceAtLeast(0)
        val hasPlacebo = config.placeboCount > 0
        val hasPause = config.schemeType != SchemeType.CONTINUOUS && config.pauseDays > 0

        // Encontra o início do próximo ciclo relevante varrendo para frente.
        var cursor = from
        var guard = 0
        while (result.size < maxCount && guard < 800) {
            val info = dayInfo(config, cursor)
            val next = cursor.plusDays(1)
            val nextInfo = dayInfo(config, next)

            when {
                config.schemeType == SchemeType.PERIODIC && nextInfo.isDoseDay && !info.isDoseDay -> {
                    result += Milestone(next, "Próxima dose",
                        "Dia de aplicar, trocar ou recolocar ${config.displayName}.")
                }
                config.schemeType == SchemeType.PERIODIC && nextInfo.isPause && !info.isPause -> {
                    result += Milestone(next, "Início da pausa",
                        "Intervalo sem ${config.displayName}, conforme o esquema.")
                }
                info.cycleDay == packSize && config.schemeType != SchemeType.PERIODIC -> {
                    if (hasPause) {
                        result += Milestone(next, "Início da pausa",
                            "Primeiro dia sem comprimido depois desta cartela.")
                    } else {
                        result += Milestone(next, "Início da próxima cartela",
                            "Nova cartela de ${config.displayName}.")
                    }
                }
                hasPause && info.slotType == SlotType.PAUSE && nextInfo.slotType != SlotType.PAUSE && nextInfo.cycleIndex != info.cycleIndex -> {
                    result += Milestone(next, "Início da próxima cartela",
                        "Retomada do uso de ${config.displayName}.")
                }
                hasPlacebo && info.isActivePill && !nextInfo.isActivePill && nextInfo.slotType == SlotType.PLACEBO_PILL -> {
                    result += Milestone(next, "Início dos placebos",
                        "Comprimidos de pausa na cartela, em geral sem o hormônio ativo.")
                }
            }
            cursor = next
            guard++
        }
        return result.distinctBy { it.date to it.label }
    }

    /** Dias do mês anterior que completam a primeira semana (segunda-feira). */
    fun leadingDatesOfMonth(firstOfMonth: LocalDate): List<LocalDate> {
        val offset = firstOfMonth.dayOfWeek.value - 1
        return (offset downTo 1).map { firstOfMonth.minusDays(it.toLong()) }
    }

    /** Progresso do ciclo que contém [today]. */
    fun progressToday(config: ContraceptiveConfig, today: LocalDate, records: Map<Long, RecordStatusLite>): CycleProgress {
        val anchor = LocalDate.ofEpochDay(config.cycleAnchorEpochDay)
        if (today.isBefore(anchor)) {
            return CycleProgress(
                totalPillDays = 0, takenCount = 0, missedCount = 0, pendingCount = 0,
                elapsedPillDays = 0,
                cycleEndDate = anchor.plusDays((config.cycleLength - 1).toLong()),
                daysRemainingInCycle = ChronoUnit.DAYS.between(today, anchor).toInt()
            )
        }
        val info = dayInfo(config, today)
        val cycleLength = config.cycleLength
        val cycleStartOffset = info.cycleIndex * cycleLength
        val cycleStart = anchor.plusDays(cycleStartOffset.toLong())
        val cycleEnd = cycleStart.plusDays((cycleLength - 1).toLong())

        var totalPillDays = 0
        var taken = 0
        var missed = 0
        var pending = 0
        var elapsedPillDays = 0

        for (d in 0 until cycleLength) {
            val day = cycleStart.plusDays(d.toLong())
            val di = dayInfo(config, day)
            val countsAsPill = when (config.schemeType) {
                SchemeType.PERIODIC -> di.isDoseDay
                else -> di.slotType == SlotType.ACTIVE_PILL || di.slotType == SlotType.PLACEBO_PILL
            }
            if (!countsAsPill) continue
            totalPillDays++
            if (day.isAfter(today)) continue
            elapsedPillDays++
            when (records[day.toEpochDay()]) {
                RecordStatusLite.TAKEN -> taken++
                RecordStatusLite.MISSED -> missed++
                RecordStatusLite.SKIPPED, null -> pending++
            }
        }

        return CycleProgress(
            totalPillDays = totalPillDays,
            takenCount = taken,
            missedCount = missed,
            pendingCount = pending,
            elapsedPillDays = elapsedPillDays,
            cycleEndDate = cycleEnd,
            daysRemainingInCycle = ChronoUnit.DAYS.between(today, cycleEnd).toInt().coerceAtLeast(0)
        )
    }

    /** Data class leve para não acoplar o domínio à entidade Room. */
    enum class RecordStatusLite { TAKEN, MISSED, SKIPPED }

    /** Registro do dia, com o horário em que a tomada foi marcada. */
    data class DoseLog(
        val status: RecordStatusLite,
        val takenAt: LocalDateTime? = null
    )

    enum class ProtectionPhase { BEFORE_START, ON_TRACK, GRACE, LAPSED }

    /**
     * Estimativa de organização. Não é previsão médica.
     * A chance sem falha usa a taxa anual publicada de uso perfeito, repartida
     * pelos dias de dose do ciclo. Fora do prazo, usa a taxa de uso típico
     * repartida pelos dias de preservativo.
     */
    data class ProtectionEstimate(
        val phase: ProtectionPhase,
        val chancePercent: Double,
        val baselinePercent: Double,
        val perMissPercent: Double,
        val urgent: Boolean,
        val graceMinutesLeft: Long?,
        val safeWindowHours: Long,
        val backupDays: Int,
        val backupEnds: LocalDate?,
        val latestMiss: LocalDate?,
        val backupStartsNow: Boolean,
        val missedDays: List<LocalDate>,
        val showDetails: Boolean,
        val doseAction: String,
        val leafletNote: String
    ) {
        val missedInCycle: Int get() = missedDays.size
    }

    /** Horas depois do lembrete em que a dose ainda conta como no prazo. */
    fun safeWindowHours(config: ContraceptiveConfig): Long = when (config.methodId) {
        "minipill" -> 3
        "patch" -> 24
        "ring" -> 48
        "injectable_monthly", "injectable_quarterly" -> 24
        else -> 12
    }

    /** Dias de preservativo depois de uma dose fora do prazo. */
    fun backupDays(config: ContraceptiveConfig): Int = when (config.methodId) {
        "minipill" -> 2
        else -> 7
    }

    fun protectionEstimate(
        config: ContraceptiveConfig,
        now: LocalDateTime,
        logs: Map<Long, DoseLog>,
        trackFrom: LocalDate = LocalDate.ofEpochDay(config.cycleAnchorEpochDay)
    ): ProtectionEstimate {
        val action = doseAction(config)
        val windowHours = safeWindowHours(config)
        val condoms = backupDays(config)
        val today = now.toLocalDate()
        val anchor = LocalDate.ofEpochDay(config.cycleAnchorEpochDay)
        val activeDays = hormoneDaysInCycle(config)
        val baseline = annualChancePercent(perfectAnnualPer100(config), activeDays)
        val elevated = annualChancePercent(typicalAnnualPer100(config), condoms)
        if (today.isBefore(anchor)) {
            return ProtectionEstimate(
                phase = ProtectionPhase.BEFORE_START,
                chancePercent = 0.0,
                baselinePercent = baseline,
                perMissPercent = elevated,
                urgent = false,
                graceMinutesLeft = null,
                safeWindowHours = windowHours,
                backupDays = condoms,
                backupEnds = null,
                latestMiss = null,
                backupStartsNow = false,
                missedDays = emptyList(),
                showDetails = false,
                doseAction = action,
                leafletNote = leafletNote(config)
            )
        }

        val doseTime = doseLocalTime(config)
        val infoToday = dayInfo(config, today)
        val cycleStart = anchor.plusDays((infoToday.cycleIndex * config.cycleLength).toLong())
        val cycleEnd = cycleStart.plusDays((config.cycleLength - 1).toLong())
        val lapses = mutableListOf<LocalDate>()
        var cursor = cycleStart
        while (!cursor.isAfter(cycleEnd)) {
            if (isLapse(config, cursor, today, now, logs, trackFrom)) lapses += cursor
            cursor = cursor.plusDays(1)
        }

        val latest = lapses.maxOrNull()
        val backupEnd = latest?.plusDays((condoms - 1).toLong())
        val inGrace = isInGrace(config, today, now, logs)
        val phase = when {
            inGrace && lapses.isEmpty() -> ProtectionPhase.GRACE
            lapses.isNotEmpty() -> ProtectionPhase.LAPSED
            else -> ProtectionPhase.ON_TRACK
        }
        val todayLog = logs[today.toEpochDay()]
        val takenToday = todayLog?.status == RecordStatusLite.TAKEN
        val urgent = infoToday.isDoseDay && !takenOnTime(config, today, logs) &&
            now.isAfter(LocalDateTime.of(today, doseTime)) &&
            (inGrace || !takenToday)
        val condomOpen = latest != null &&
            !latest.isAfter(today) &&
            !today.isAfter(latest.plusDays((condoms - 1).toLong()))

        return ProtectionEstimate(
            phase = phase,
            chancePercent = baseline + lapses.size * elevated,
            baselinePercent = baseline,
            perMissPercent = elevated,
            urgent = urgent,
            graceMinutesLeft = if (inGrace) {
                ChronoUnit.MINUTES.between(now, deadline(config, today)).coerceAtLeast(0)
            } else {
                null
            },
            safeWindowHours = windowHours,
            backupDays = condoms,
            backupEnds = backupEnd,
            latestMiss = latest,
            backupStartsNow = condomOpen,
            missedDays = lapses.sorted(),
            showDetails = inGrace || lapses.isNotEmpty(),
            doseAction = action,
            leafletNote = leafletNote(config)
        )
    }

    fun formatChancePercent(percent: Double): String {
        val hundredths = kotlin.math.round(percent * 100.0).toLong()
        val abs = kotlin.math.abs(hundredths)
        val whole = abs / 100
        val frac = (abs % 100).toString().padStart(2, '0')
        return "$whole,$frac%"
    }

    fun formatRemaining(minutes: Long): String {
        val safe = minutes.coerceAtLeast(0)
        if (safe < 1) return "menos de 1 min"
        val hours = safe / 60
        val mins = safe % 60
        return when {
            hours > 0 && mins > 0 -> "$hours h $mins min"
            hours > 0 -> "$hours h"
            else -> "$mins min"
        }
    }

    private fun doseAction(config: ContraceptiveConfig): String = when (config.methodId) {
        "patch" -> "Troque o adesivo"
        "ring" -> "Recoloque o anel"
        "injectable_monthly", "injectable_quarterly" -> "Aplique a injeção"
        else -> "Tome a pílula"
    }

    private fun perfectAnnualPer100(config: ContraceptiveConfig): Double = when (config.methodId) {
        "injectable_monthly", "injectable_quarterly" -> 0.2
        else -> 0.3
    }

    private fun typicalAnnualPer100(config: ContraceptiveConfig): Double = when (config.methodId) {
        "injectable_monthly", "injectable_quarterly" -> 4.0
        else -> 7.0
    }

    /** Taxa anual (por 100 pessoas) repartida em [days] dias, já em percentual. */
    private fun annualChancePercent(perHundredPerYear: Double, days: Int): Double =
        perHundredPerYear * days.coerceAtLeast(1) / 365.0

    private fun hormoneDaysInCycle(config: ContraceptiveConfig): Int {
        val anchor = LocalDate.ofEpochDay(config.cycleAnchorEpochDay)
        var count = 0
        for (offset in 0 until config.cycleLength) {
            if (dayInfo(config, anchor.plusDays(offset.toLong())).isDoseDay) count++
        }
        return count.coerceAtLeast(1)
    }

    private fun doseLocalTime(config: ContraceptiveConfig): LocalTime {
        val minutes = config.reminderMinutesOfDay.coerceIn(0, 23 * 60 + 59)
        return LocalTime.of(minutes / 60, minutes % 60)
    }

    private fun deadline(config: ContraceptiveConfig, day: LocalDate): LocalDateTime =
        LocalDateTime.of(day, doseLocalTime(config)).plusHours(safeWindowHours(config))

    private fun takenOnTime(config: ContraceptiveConfig, day: LocalDate, logs: Map<Long, DoseLog>): Boolean {
        val log = logs[day.toEpochDay()] ?: return false
        if (log.status != RecordStatusLite.TAKEN) return false
        val takenAt = log.takenAt ?: return true
        return !takenAt.isAfter(deadline(config, day))
    }

    private fun isInGrace(
        config: ContraceptiveConfig,
        today: LocalDate,
        now: LocalDateTime,
        logs: Map<Long, DoseLog>
    ): Boolean {
        if (!dayInfo(config, today).isDoseDay) return false
        if (logs[today.toEpochDay()]?.status == RecordStatusLite.MISSED) return false
        if (takenOnTime(config, today, logs)) return false
        val scheduled = LocalDateTime.of(today, doseLocalTime(config))
        val limit = deadline(config, today)
        return now.isAfter(scheduled) && !now.isAfter(limit)
    }

    private fun leafletNote(config: ContraceptiveConfig): String = when (config.methodId) {
        "minipill" ->
            "Na bula da minipílula de noretisterona, atraso de mais de 3 horas pede preservativo nas 48 horas seguintes. Essa bula cita cerca de 0,5% de falha no ano com uso rigoroso e cerca de 5% quando há atraso ou omissão."
        "injectable_monthly", "injectable_quarterly" ->
            "A bula do injetável tem regra própria de atraso. Esta tela usa 24 horas e 7 dias de preservativo só como organização, até a bula desse produto ser conferida."
        else ->
            "Na bula do Ciclo 21, atraso menor que 12 horas não pede preservativo. Atraso maior que 12 horas, ou mais de um comprimido, pede preservativo nos 7 dias seguintes. A bula não informa um percentual por comprimido."
    }

    private fun isLapse(
        config: ContraceptiveConfig,
        day: LocalDate,
        today: LocalDate,
        now: LocalDateTime,
        logs: Map<Long, DoseLog>,
        trackFrom: LocalDate
    ): Boolean {
        if (!dayInfo(config, day).isDoseDay) return false
        if (takenOnTime(config, day, logs)) return false
        val log = logs[day.toEpochDay()]
        if (log?.status == RecordStatusLite.MISSED) return true
        val lateTake = log?.status == RecordStatusLite.TAKEN &&
            log.takenAt != null &&
            log.takenAt.isAfter(deadline(config, day))
        if (lateTake) return true
        if (day.isAfter(today) || day.isBefore(trackFrom)) return false
        return day.isBefore(today) || now.isAfter(deadline(config, day))
    }

    /** Texto do status do dia para UI. */
    fun statusLabel(info: DayInfo, record: RecordStatusLite?): String = when {
        record == RecordStatusLite.TAKEN -> "Tomada registrada"
        record == RecordStatusLite.MISSED -> "Não tomada"
        info.slotType == SlotType.PAUSE -> "Pausa"
        info.slotType == SlotType.INTERVAL -> "Intervalo"
        info.isPlacebo -> "Placebo"
        info.isDoseDay -> "Dia de dose"
        else -> "Pendente"
    }
}
