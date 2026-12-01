package com.livetapai.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.livetapai.app.session.SessionStatus
import com.livetapai.app.ui.theme.LT

fun statusLabel(s: SessionStatus) = when (s) {
    SessionStatus.RUNNING -> "EM ANDAMENTO"
    SessionStatus.PAUSED -> "PAUSADO"
    SessionStatus.FINISHED -> "CONCLUÍDO"
    SessionStatus.IDLE -> "PARADO"
}

fun statusColor(s: SessionStatus) = when (s) {
    SessionStatus.RUNNING -> LT.Success
    SessionStatus.PAUSED -> LT.Warn
    SessionStatus.FINISHED -> LT.Primary
    SessionStatus.IDLE -> LT.Muted
}

/** Indicador visual de funcionamento: pulsa em verde enquanto a sessão está rodando. */
@Composable
fun StatusDot(status: SessionStatus, size: Dp = 12.dp) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "pulseAlpha",
    )
    Box(
        Modifier
            .size(size)
            .alpha(if (status == SessionStatus.RUNNING) pulse else 1f)
            .background(statusColor(status), CircleShape)
    )
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = LT.Surface,
        border = BorderStroke(1.dp, LT.Outline),
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}
