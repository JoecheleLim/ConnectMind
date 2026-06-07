package com.example.connectmind.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connectmind.ui.components.DailyRewardDialog
import com.example.connectmind.ui.components.SoundButton
import com.example.connectmind.ui.components.SoundIconButton
import com.example.connectmind.ui.components.SoundOutlinedButton
import com.example.connectmind.ui.components.soundClickable
import com.example.connectmind.ui.theme.cmColors
import com.example.connectmind.ui.theme.cmDimens
import com.example.connectmind.viewmodel.AppViewModel
import kotlinx.coroutines.delay

@Composable
fun MainMenuScreen(
    appViewModel: AppViewModel,
    onPlayVsAi: () -> Unit,
    onPlayVsPlayer: () -> Unit,
    onResume: () -> Unit,
    onStatistics: () -> Unit,
    onSettings: () -> Unit,
    onTutorial: () -> Unit,
    onCalendar: () -> Unit
) {
    val colors = cmColors
    val hasSaved by appViewModel.hasSavedGame.collectAsState()
    val dailyReward by appViewModel.dailyReward.collectAsState()
    val showDialog by appViewModel.showDailyRewardDialog.collectAsState()
    val undosEarned by appViewModel.pendingRewardUndos.collectAsState()
    val dimens = cmDimens

    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(100); alpha.animateTo(1f, tween(500)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(start = dimens.screenPadding, end = dimens.screenPadding, top = 16.dp, bottom = 40.dp)
            .alpha(alpha.value),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Header ────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "🧠 ConnectMind",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    "Cognitive Training",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary
                )
            }
            SoundIconButton(
                onClick = onSettings,
                modifier = Modifier
                    .size(56.dp)
                    .offset(x = 10.dp)
            ) {
                Icon(
                    Icons.Default.Settings, 
                    contentDescription = "Settings", 
                    tint = colors.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Reward badge ──────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colors.primary.copy(alpha = 0.12f))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                "↩️ ${dailyReward.undoBalance} Undos  ·  🔥 ${dailyReward.currentStreak} day streak",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.primary
            )
        }

        Spacer(Modifier.height(36.dp))

        // ── Play buttons ──────────────────────────────────────────────────
        MenuButton("▶  Play vs AI", colors.primary, colors.onPrimary, onClick = onPlayVsAi)
        Spacer(Modifier.height(12.dp))
        MenuButton("👥  Pass & Play", colors.secondary, colors.onPrimary, onClick = onPlayVsPlayer)

        if (hasSaved) {
            Spacer(Modifier.height(12.dp))
            SoundOutlinedButton(
                onClick = onResume,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("⏸  Continue Game", style = MaterialTheme.typography.titleMedium, color = colors.primary)
            }
        }

        Spacer(Modifier.weight(1f))

        // ── Bottom navigation ─────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.navBarSpacing, Alignment.CenterHorizontally)
        ) {
            BottomNavItem("📊", "Stats", onClick = onStatistics, modifier = Modifier.weight(1f))
            BottomNavItem("🎓", "Tutorial", onClick = onTutorial, modifier = Modifier.weight(1f))
            BottomNavItem("📅", "Calendar", onClick = onCalendar, modifier = Modifier.weight(1f))
        }
    }

    if (showDialog) {
        DailyRewardDialog(
            rewardState = dailyReward,
            undosEarned = undosEarned,
            onDismiss = { 
                appViewModel.dismissDailyRewardDialog() 
            }
        )
    }
}

@Composable
private fun MenuButton(
    text: String,
    bgColor: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val dimens = cmDimens
    SoundButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(dimens.buttonHeight),
        shape = RoundedCornerShape(dimens.buttonShape),
        colors = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = textColor)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BottomNavItem(emoji: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = cmColors
    val dimens = cmDimens
    ElevatedCard(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = colors.primary.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(20.dp))
            .soundClickable(onClick = onClick),
        colors = CardDefaults.elevatedCardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = dimens.navItemPaddingV)
        ) {
            Text(emoji, fontSize = 26.sp)
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
        }
    }
}
