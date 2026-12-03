package com.example.cartelinha.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.cartelinha.core.AppContainer
import com.example.cartelinha.data.model.RecordStatus
import com.example.cartelinha.data.model.SlotType
import com.example.cartelinha.domain.CycleCalculator
import com.example.cartelinha.ui.components.AppCard
import com.example.cartelinha.ui.components.AppPrimaryButton
import com.example.cartelinha.ui.components.AppSecondaryButton
import com.example.cartelinha.ui.components.AppProgressBar
import com.example.cartelinha.ui.components.CaptionText
import com.example.cartelinha.ui.components.EmptyState
import com.example.cartelinha.ui.components.HighlightCard
import com.example.cartelinha.ui.components.LoadingBox
import com.example.cartelinha.ui.components.SectionHeader
import com.example.cartelinha.ui.components.StatusChip
import com.example.cartelinha.ui.theme.AppColors
import com.example.cartelinha.ui.viewmodel.HomeUiState
import com.example.cartelinha.ui.viewmodel.HomeViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFmt = DateTimeFormatter.ofPattern("dd 'de' MMMM", Locale("pt", "BR"))
private val dayFmt = DateTimeFormatter.ofPattern("d 'de' MMMM", Locale("pt", "BR"))

@Composable
fun HomeScreen(container: AppContainer, modifier: Modifier = Modifier) {
    val vm = androidx.lifecycle.viewmodel.compose.viewModel { HomeViewModel(container) }
    val state by vm.uiState.collectAsState()

    when {
        state.loading -> LoadingBox(modifier)
        state.config == null -> EmptyState(
            icon = Icons.Filled.Schedule,
            title = "Configure seu anticoncepcional",
            subtitle = "Selecione seu método e esquema para começar a acompanhar sua rotina.",
            modifier = modifier
        )
        else -> WomanHome(state, vm::markTaken, vm::markMissed, modifier)
    }
}

@Composable
private fun WomanHome(
    state: HomeUiState,
    onTaken: () -> Unit,
    onMissed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = state.config!!
    val info = state.todayInfo
    val today = LocalDate.now()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.CreamBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(20.dp))

        val loggedName = state.partnerName.trim()
        Text(
            if (loggedName.isBlank()) "Olá" else "Olá, $loggedName",
            style = MaterialTheme.typography.headlineMedium,
            color = AppColors.TextTitle
        )
        Spacer(Modifier.height(4.dp))
        CaptionText("Vamos acompanhar sua rotina de hoje?")

        Spacer(Modifier.height(20.dp))

        HighlightCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        cfg.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.TextTitle,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        state.reminderTime,
                        style = MaterialTheme.typography.displaySmall,
                        color = AppColors.Peach700,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Hoje — ${today.format(dateFmt)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.Peach800
                    )
                }
                Spacer(Modifier.width(12.dp))
                val (chipBg, chipFg) = todayStatusColors(state)
                StatusChip(text = todayStatusLabel(state), background = chipBg, foreground = chipFg)
            }

            val canLog = info?.slotType == SlotType.ACTIVE_PILL || info?.slotType == SlotType.PLACEBO_PILL
            if (canLog && state.todayStatus != RecordStatus.TAKEN) {
                Spacer(Modifier.height(16.dp))
                AppPrimaryButton("Registrar que tomei", onClick = onTaken, icon = Icons.Filled.CheckCircle)
                Spacer(Modifier.height(8.dp))
                AppSecondaryButton("Não tomei hoje", onClick = onMissed)
            } else if (state.todayStatus == RecordStatus.TAKEN) {
                Spacer(Modifier.height(12.dp))
                StatusChip("✓ Registrado", AppColors.SuccessGreenSoft, AppColors.SuccessGreenText)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Progresso da cartela
        state.progress?.let { p ->
            AppCard {
                SectionHeader("Progresso do ciclo")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        "${p.takenCount} de ${p.totalPillDays} registrados",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.TextTitle,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    CaptionText("${p.daysRemainingInCycle} dias restantes")
                }
                Spacer(Modifier.height(10.dp))
                AppProgressBar(
                    progress = if (p.totalPillDays > 0) p.takenCount.toFloat() / p.totalPillDays else 0f
                )
                p.cycleEndDate?.let {
                    Spacer(Modifier.height(12.dp))
                    CaptionText("Término: ${it.format(dateFmt)}")
                }
            }
            Spacer(Modifier.height(24.dp))
        }


        state.protection?.let { protection ->
            SectionHeader("Chance média")
            Spacer(Modifier.height(8.dp))
            ProtectionCard(protection)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ProtectionCard(estimate: CycleCalculator.ProtectionEstimate) {
    var open by remember { mutableStateOf(false) }
    val chance = shownChance(estimate)
    val calm = !estimate.urgent
    AppCard(
        containerColor = if (calm) AppColors.Sand50 else AppColors.AlertRedSoft,
        borderColor = if (calm) AppColors.Sand300 else AppColors.AlertRed.copy(alpha = 0.45f)
    ) {
        Text(
            if (estimate.phase == CycleCalculator.ProtectionPhase.BEFORE_START) "Ciclo ainda não começou"
            else "Chance estimada",
            style = MaterialTheme.typography.labelLarge,
            color = if (calm) AppColors.TextSecondary else AppColors.AlertRedText
        )
        if (estimate.phase != CycleCalculator.ProtectionPhase.BEFORE_START) {
            Spacer(Modifier.height(4.dp))
            Text(
                chance,
                style = MaterialTheme.typography.titleMedium,
                color = if (estimate.urgent) AppColors.AlertRedText else AppColors.Peach700,
                fontWeight = FontWeight.SemiBold
            )
            if (estimate.phase == CycleCalculator.ProtectionPhase.LAPSED) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Use outro meio como o preservativo para se proteger.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextPrimary
                )
            }
        }
        if (estimate.urgent && estimate.graceMinutesLeft != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                "${estimate.doseAction}. Você tem ${CycleCalculator.formatRemaining(estimate.graceMinutesLeft)} até ficar desprotegida.",
                style = MaterialTheme.typography.titleMedium,
                color = AppColors.AlertRedText
            )
        } else if (estimate.urgent) {
            Spacer(Modifier.height(12.dp))
            Text(
                "${estimate.doseAction}. O prazo seguro desta dose já passou.",
                style = MaterialTheme.typography.titleMedium,
                color = AppColors.AlertRedText
            )
        }
        if (estimate.showDetails && estimate.phase == CycleCalculator.ProtectionPhase.LAPSED && estimate.missedDays.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                missedDaysLine(estimate.missedDays),
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.AlertRedText
            )
            estimate.backupEnds?.let { end ->
                Spacer(Modifier.height(4.dp))
                Text(
                    "Preservativo: usar até ${end.format(dayFmt)}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextPrimary
                )
            }
        }
        if (estimate.showDetails) {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { open = true }) {
                Text("Ver orientação", color = if (calm) AppColors.Peach700 else AppColors.AlertRedText)
            }
        }
        Spacer(Modifier.height(4.dp))
        CaptionText("Estimativa para organizar a rotina. Não é previsão médica.")
    }
    if (open) {
        ProtectionDialog(estimate, onClose = { open = false })
    }
}

@Composable
private fun ProtectionDialog(
    estimate: CycleCalculator.ProtectionEstimate,
    onClose: () -> Unit
) {
    val chance = shownChance(estimate)
    val perMiss = CycleCalculator.formatChancePercent(estimate.perMissPercent)
    val baseline = CycleCalculator.formatChancePercent(estimate.baselinePercent)
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AppColors.Sand50,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text("Orientação deste ciclo", style = MaterialTheme.typography.titleLarge, color = AppColors.TextTitle)
                Spacer(Modifier.height(4.dp))
                Text(
                    chance,
                    style = MaterialTheme.typography.titleMedium,
                    color = AppColors.Peach700,
                    fontWeight = FontWeight.SemiBold
                )
                CaptionText(
                    when (estimate.missedDays.size) {
                        0 -> "Nenhuma dose fora do prazo neste ciclo."
                        1 -> "1 dose fora do prazo neste ciclo."
                        else -> "${estimate.missedDays.size} doses fora do prazo neste ciclo."
                    }
                )
                Spacer(Modifier.height(16.dp))
                MissTable(estimate, baseline, perMiss, chance)
                Spacer(Modifier.height(16.dp))
                Text("O que a bula diz", style = MaterialTheme.typography.titleMedium, color = AppColors.Peach800)
                Spacer(Modifier.height(4.dp))
                CaptionText(estimate.leafletNote)
                Spacer(Modifier.height(12.dp))
                Text("Como a referência sobe", style = MaterialTheme.typography.titleMedium, color = AppColors.Peach800)
                Spacer(Modifier.height(4.dp))
                CaptionText(
                    "Sem falha, a referência do ciclo é ${CycleCalculator.formatChancePercent(estimate.baselinePercent)}. " +
                        "Cada dose fora do prazo soma $perMiss, que é a taxa de uso com falha repartida nos ${estimate.backupDays} dias de preservativo. " +
                        "A bula não publica esse percentual."
                )
                if (estimate.graceMinutesLeft != null) {
                    Spacer(Modifier.height(8.dp))
                    CaptionText(
                        "Ainda há ${CycleCalculator.formatRemaining(estimate.graceMinutesLeft)} para registrar a dose de hoje dentro do prazo."
                    )
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) {
                    Text("Entendi", color = AppColors.Peach700)
                }
            }
        }
    }
}

@Composable
private fun MissTable(
    estimate: CycleCalculator.ProtectionEstimate,
    baseline: String,
    perMiss: String,
    total: String
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Peach50)
    ) {
        TableLine("Dia", "No calendário", "Soma", header = true)
        TableLine("Rotina", "Sem falha", baseline, header = false)
        estimate.missedDays.forEach { day ->
            TableLine(day.format(dayFmt), "Fora do prazo", "+$perMiss", header = false)
        }
        TableLine("Total", "${estimate.missedDays.size} doses", total, header = true)
    }
}

private fun shownChance(estimate: CycleCalculator.ProtectionEstimate): String {
    val base = kotlin.math.round(estimate.baselinePercent * 100.0).toLong()
    val each = kotlin.math.round(estimate.perMissPercent * 100.0).toLong()
    val hundredths = base + estimate.missedDays.size * each
    val abs = kotlin.math.abs(hundredths)
    val whole = abs / 100
    val frac = (abs % 100).toString().padStart(2, '0')
    return "$whole,$frac%"
}

@Composable
private fun TableLine(first: String, second: String, third: String, header: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (header) AppColors.Peach100 else AppColors.Sand50)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            first,
            modifier = Modifier.weight(1.4f),
            style = MaterialTheme.typography.bodyLarge,
            color = if (header) AppColors.Peach800 else AppColors.TextPrimary
        )
        Text(
            second,
            modifier = Modifier.weight(1.2f).padding(horizontal = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = AppColors.TextSecondary
        )
        Text(
            third,
            modifier = Modifier.weight(0.9f),
            style = MaterialTheme.typography.bodyLarge,
            color = AppColors.Peach700,
            textAlign = TextAlign.End
        )
    }
}

private fun missedDaysLine(days: List<LocalDate>): String {
    val formatted = days.map { it.format(dayFmt) }
    val joined = when (formatted.size) {
        1 -> formatted.first()
        else -> formatted.dropLast(1).joinToString(", ") + " e " + formatted.last()
    }
    return "Não tomado: $joined"
}

private fun todayStatusLabel(state: HomeUiState): String = when (state.todayStatus) {
    RecordStatus.TAKEN -> "Tomada ✓"
    RecordStatus.MISSED -> "Não tomada"
    else -> when (state.todayInfo?.slotType) {
        SlotType.PAUSE -> "Pausa"
        SlotType.PLACEBO_PILL -> "Placebo"
        SlotType.INTERVAL -> "Intervalo"
        else -> "Pendente"
    }
}

private fun todayStatusColors(state: HomeUiState): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> =
    when (state.todayStatus) {
        RecordStatus.TAKEN -> AppColors.SuccessGreenSoft to AppColors.SuccessGreenText
        RecordStatus.MISSED -> AppColors.AlertRedSoft to AppColors.AlertRedText
        else -> when (state.todayInfo?.slotType) {
            SlotType.PAUSE, SlotType.INTERVAL -> AppColors.Sand200 to AppColors.TextPrimary
            SlotType.PLACEBO_PILL -> AppColors.WarningYellowSoft to AppColors.WarningYellowText
            else -> AppColors.Sand50 to AppColors.Peach700
        }
    }
