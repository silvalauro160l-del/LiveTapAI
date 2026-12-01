package com.livetapai.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livetapai.app.data.AppSettings
import com.livetapai.app.data.SessionRecord
import com.livetapai.app.session.SessionManager
import com.livetapai.app.session.SessionState
import com.livetapai.app.session.SessionStatus
import com.livetapai.app.ui.theme.LT
import com.livetapai.app.util.formatDateTime
import com.livetapai.app.util.formatSeconds
import com.livetapai.app.util.formatTime

@Composable
fun MainScreen(
    state: SessionState,
    settings: AppSettings,
    history: List<SessionRecord>,
    onSelectMinutes: (Int) -> Unit,
    onStart: () -> Unit,
    onTogglePause: () -> Unit,
    onStop: () -> Unit,
    onAction: (Int) -> Unit,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
    onClearHistory: () -> Unit,
) {
    Box(
        Modifier.fillMaxSize().background(LT.Bg).statusBarsPadding().navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Header(state.status)
            TimerPanel(state)
            DurationPanel(state, onSelectMinutes)
            ControlsRow(state, onStart, onTogglePause, onStop)
            CounterPanel(state, onAction)
            SettingsPanel(settings, onSettingsChange)
            HistoryPanel(history, onClearHistory)
            Text(
                "O Live Tap AI nunca toca, curte ou interage por você. O contador é manual, " +
                    "nada roda escondido e você pode encerrar a qualquer momento.",
                color = LT.Muted, fontSize = 12.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun Header(status: SessionStatus) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Live Tap AI", color = LT.OnSurface, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Assistente de sessão para lives", color = LT.Muted, fontSize = 13.sp)
        }
        Row(
            Modifier
                .background(LT.Surface2, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusDot(status)
            Text(statusLabel(status), color = statusColor(status), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TimerPanel(state: SessionState) {
    val progress by animateFloatAsState(state.progress, label = "progress")
    Panel(Modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val ring = minOf(maxWidth * 0.8f, 280.dp)
            Box(contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(ring)) {
                    val stroke = 14.dp.toPx()
                    val topLeft = Offset(stroke / 2, stroke / 2)
                    val arc = Size(size.width - stroke, size.height - stroke)
                    drawArc(LT.Surface2, 0f, 360f, false, topLeft, arc, style = Stroke(stroke))
                    drawArc(
                        brush = Brush.sweepGradient(listOf(LT.Violet, LT.Primary, LT.Violet)),
                        startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                        topLeft = topLeft, size = arc, style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        formatTime(state.remainingMillis),
                        color = if (state.status == SessionStatus.PAUSED) LT.Warn else LT.OnSurface,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Light,
                        fontSize = (ring.value * 0.2f).sp,
                    )
                    Text("restante", color = LT.Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun DurationPanel(state: SessionState, onSelect: (Int) -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Text("Duração da sessão", color = LT.Muted, fontSize = 12.sp)
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SessionManager.DURATIONS.forEach { m ->
                FilterChip(
                    selected = state.selectedMinutes == m,
                    onClick = { onSelect(m) },
                    enabled = !state.isActive,
                    label = { Text("$m min", maxLines = 1, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ControlsRow(
    state: SessionState,
    onStart: () -> Unit,
    onTogglePause: () -> Unit,
    onStop: () -> Unit,
) {
    val active = state.isActive
    val shape = RoundedCornerShape(16.dp)
    val pad = PaddingValues(horizontal = 4.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onStart, enabled = !active, shape = shape, contentPadding = pad,
            modifier = Modifier.weight(1f).height(56.dp),
        ) { Text("INICIAR", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1) }
        FilledTonalButton(
            onClick = onTogglePause, enabled = active, shape = shape, contentPadding = pad,
            modifier = Modifier.weight(1f).height(56.dp),
        ) {
            Text(
                if (state.status == SessionStatus.PAUSED) "RETOMAR" else "PAUSAR",
                fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1,
            )
        }
        Button(
            onClick = onStop, enabled = active, shape = shape, contentPadding = pad,
            colors = ButtonDefaults.buttonColors(
                containerColor = LT.Danger, contentColor = Color.White,
                disabledContainerColor = LT.Surface2, disabledContentColor = LT.Muted,
            ),
            modifier = Modifier.weight(1f).height(56.dp),
        ) { Text("ENCERRAR", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1) }
    }
}

@Composable
private fun CounterPanel(state: SessionState, onAction: (Int) -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Text("Ações manuais", color = LT.Muted, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${state.actionCount}", color = LT.OnSurface, fontSize = 44.sp,
                fontWeight = FontWeight.Light, modifier = Modifier.weight(1f),
            )
            OutlinedButton(onClick = { onAction(-1) }, enabled = state.isActive) { Text("−1") }
            Button(
                onClick = { onAction(1) }, enabled = state.isActive,
                modifier = Modifier.padding(start = 8.dp),
            ) { Text("+1 AÇÃO", fontWeight = FontWeight.Bold) }
        }
        Text(
            "Toque em +1 para anotar cada ação que VOCÊ fizer. O app apenas conta; não realiza nada por você.",
            color = LT.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun SettingsPanel(settings: AppSettings, onChange: ((AppSettings) -> AppSettings) -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Text("Configurações", color = LT.Muted, fontSize = 12.sp)
        SwitchRow("Janela flutuante", "Controles sobre outros apps (pede permissão)", settings.showOverlay) { v ->
            onChange { it.copy(showOverlay = v) }
        }
        SwitchRow("Vibrar ao terminar", "Aviso quando o tempo acabar", settings.vibrateOnFinish) { v ->
            onChange { it.copy(vibrateOnFinish = v) }
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = LT.OnSurface, fontSize = 15.sp)
            Text(subtitle, color = LT.Muted, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun HistoryPanel(history: List<SessionRecord>, onClear: () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Últimas sessões", color = LT.Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
            if (history.isNotEmpty()) TextButton(onClick = onClear) { Text("Limpar", fontSize = 12.sp) }
        }
        if (history.isEmpty()) {
            Text("Nenhuma sessão ainda.", color = LT.Muted, fontSize = 14.sp)
        } else {
            history.take(5).forEach { r ->
                Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                    Row {
                        Text(formatDateTime(r.startedAt), color = LT.OnSurface, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(
                            if (r.completed) "Concluída" else "Encerrada",
                            color = if (r.completed) LT.Success else LT.Warn, fontSize = 12.sp,
                        )
                    }
                    Text(
                        "${formatSeconds(r.elapsedSeconds)} de ${r.plannedMinutes} min · ${r.actions} ações manuais",
                        color = LT.Muted, fontSize = 12.sp,
                    )
                }
            }
        }
    }
}
