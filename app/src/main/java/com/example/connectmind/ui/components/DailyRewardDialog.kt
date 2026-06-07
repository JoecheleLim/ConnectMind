package com.example.connectmind.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.connectmind.data.models.DailyRewardState
import com.example.connectmind.game.LocalSoundManager
import com.example.connectmind.ui.components.SoundButton
import com.example.connectmind.ui.theme.cmColors

@Composable
fun DailyRewardDialog(
    rewardState: DailyRewardState,
    undosEarned: Int,
    onDismiss: () -> Unit
) {
    val colors = cmColors
    val soundManager = LocalSoundManager.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { 
        if (rewardState.currentStreak > 0 && rewardState.currentStreak % 7 == 0) {
            soundManager.playAchievement()
        } else {
            soundManager.playReward()
        }
        visible = true 
    }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.6f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dialog_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .scale(scale)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎁", fontSize = 56.sp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "Daily Reward!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Day ${rewardState.currentStreak} Streak",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        "+$undosEarned Undo${if (undosEarned != 1) "s" else ""}",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(24.dp))
                SoundButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Claim Reward", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
