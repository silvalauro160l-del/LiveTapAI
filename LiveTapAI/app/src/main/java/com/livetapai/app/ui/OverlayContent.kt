package com.livetapai.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livetapai.app.session.SessionManager
import com.livetapai.app.session.SessionStatus
import com.livetapai.app.ui.theme.LT
import com.livetapai.app.util.formatTime

/** Conteúdo do card flutuante. A barra do topo é a alça para arrastar. */
@Composable
fun OverlayContent(
    onToggle: () -> Unit,
    onAction: () -> Unit,
    onStop: () -> Unit,
    onDrag: (Float, Float) -> Unit,
) {
    val state by SessionManager.state.collectAsState()
    val paused = state.status == SessionStatus.PAUSED

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = LT.Surface.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, LT.Outline),
        shadowElevation = 8.dp,
    ) {
        Column(Modifier.width(214.dp).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            onDrag(drag.x, drag.y)
                        }
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusDot(state.status, 10.dp)
                Spacer(Modifier.width(8.dp))
                Text("Live Tap AI", color = LT.OnSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                Text("⋮⋮", color = LT.Muted, fontSize = 14.sp)
            }
            Text(
                formatTime(state.remainingMillis),
                color = if (paused) LT.Warn else LT.OnSurface,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Light,
                fontSize = 36.sp,
            )
            Text("Ações manuais: ${state.actionCount}", color = LT.Muted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = onToggle,
                    modifier = Modifier.weight(1f).height(40.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) { Text(if (paused) "Retomar" else "Pausar", fontSize = 12.sp, maxLines = 1) }
                Button(
                    onClick = onAction,
                    modifier = Modifier.weight(1f).height(40.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) { Text("+1 ação", fontSize = 12.sp, maxLines = 1) }
            }
            Button(
                onClick = onStop,
                modifier = Modifier.fillMaxWidth().height(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LT.Danger, contentColor = Color.White),
            ) { Text("ENCERRAR", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
    }
}
