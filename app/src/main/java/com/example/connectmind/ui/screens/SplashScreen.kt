package com.example.connectmind.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connectmind.ui.theme.cmColors
import com.example.connectmind.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(appViewModel: AppViewModel, onFinished: () -> Unit) {
    val colors = cmColors

    val scale = remember { Animatable(0.5f) }
    val alpha = remember { Animatable(0f) }
    val rotation = remember { Animatable(-60f) }

    LaunchedEffect(Unit) {
        launch { scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
        launch { alpha.animateTo(1f, tween(400)) }
        launch { rotation.animateTo(0f, tween(900, easing = FastOutSlowInEasing)) }
        delay(1300)
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "🧠", fontSize = 80.sp,
                modifier = Modifier
                    .scale(scale.value)
                    .rotate(rotation.value)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "ConnectMind",
                style = MaterialTheme.typography.displayMedium,
                color = colors.primary,
                modifier = Modifier.alpha(alpha.value)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Cognitive Training",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
                modifier = Modifier.alpha(alpha.value)
            )
            Spacer(Modifier.height(24.dp))
            // Author attribution
            Box(
                modifier = Modifier
                    .alpha(alpha.value)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .background(colors.primary.copy(alpha = 0.08f))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Joechele Lim Qiu Ying",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "24004535",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }
            }

        }
    }

}
