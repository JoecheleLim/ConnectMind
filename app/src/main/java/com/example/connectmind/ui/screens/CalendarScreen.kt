package com.example.connectmind.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connectmind.ui.components.SoundIconButton
import com.example.connectmind.ui.components.soundClickable
import com.example.connectmind.ui.theme.cmColors
import com.example.connectmind.ui.theme.cmDimens
import com.example.connectmind.viewmodel.AppViewModel
import com.example.connectmind.viewmodel.DailyStats
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(appViewModel: AppViewModel, onBack: () -> Unit) {
    val colors = cmColors
    val dimens = cmDimens
    val dailyReward by appViewModel.dailyReward.collectAsState()
    val history by appViewModel.calendarHistory.collectAsState()

    val currentMonth = YearMonth.now()
    val today = LocalDate.now()

    var selectedDay by remember { mutableStateOf<LocalDate?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(start = dimens.screenPadding, end = dimens.screenPadding, top = 16.dp, bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.offset(x = (-12).dp)) {
            SoundIconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = colors.textPrimary)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                "Training Journal", 
                style = MaterialTheme.typography.headlineMedium, 
                color = colors.textPrimary
            )
        }

        Spacer(Modifier.height(24.dp))

        // ── Active Streak Card ──────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🔥 Current Streak", style = MaterialTheme.typography.titleMedium, color = colors.textSecondary)
            Spacer(Modifier.height(4.dp))
            Text(
                "${dailyReward.currentStreak} Days", 
                style = MaterialTheme.typography.displayMedium, 
                color = colors.primary
            )
        }

        Spacer(Modifier.height(32.dp))

        // ── Month Title ─────────────────────────────────────────────────────────
        Text(
            currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + currentMonth.year,
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // ── Calendar Grid ───────────────────────────────────────────────────────
        val daysInMonth = currentMonth.lengthOfMonth()
        val firstDayOfWeek = currentMonth.atDay(1).dayOfWeek.value // 1 (Mon) - 7 (Sun)
        
        // Days of week header (Mon-Sun)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                Text(
                    day,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.heightIn(max = 400.dp), // constraint for scrollable column
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Empty slots for days before 1st of month
            items(firstDayOfWeek - 1) {
                Box(Modifier.aspectRatio(1f))
            }
            
            // Actual days
            items(daysInMonth) { dayIndex ->
                val date = currentMonth.atDay(dayIndex + 1)
                val stats = history[date]
                val isToday = date == today
                val isFuture = date.isAfter(today)
                val isCompleted = stats != null && stats.gamesPlayed > 0
                
                CalendarDay(
                    date = date,
                    isToday = isToday,
                    isFuture = isFuture,
                    isCompleted = isCompleted,
                    onClick = {
                        if (isCompleted || isToday || date.isBefore(today)) {
                            selectedDay = date
                            showDialog = true
                        }
                    }
                )
            }
        }
        
        Spacer(Modifier.height(32.dp))
        
        // ── Legend ─────────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
        ) {
            LegendItem(color = colors.primary, label = "Trained")
            LegendItem(color = colors.textSecondary.copy(alpha = 0.2f), label = "Missed", isOutlined = true)
            LegendItem(color = colors.secondary, label = "Today", isToday = true)
        }
    }

    // ── Detail Popup ──────────────────────────────────────────────────────────
    if (showDialog && selectedDay != null) {
        val date = selectedDay!!
        val stats = history[date] ?: DailyStats()
        
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    "${date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${date.dayOfMonth}, ${date.year}",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (stats.gamesPlayed > 0) {
                        Text("🎮 Played: ${stats.gamesPlayed} games", style = MaterialTheme.typography.bodyLarge)
                        val winRate = if (stats.gamesPlayed > 0) (stats.wins * 100) / stats.gamesPlayed else 0
                        Text("🏆 Win rate: $winRate%", style = MaterialTheme.typography.bodyLarge)
                        Text("↩️ Undos used: ${stats.undosUsed}", style = MaterialTheme.typography.bodyLarge)
                    } else if (date == today) {
                        Text("You haven't played any games today. Time to train!", style = MaterialTheme.typography.bodyLarge)
                    } else {
                        Text("No training logged on this day.", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Close", style = MaterialTheme.typography.labelLarge)
                }
            },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary
        )
    }
}

@Composable
private fun CalendarDay(
    date: LocalDate,
    isToday: Boolean,
    isFuture: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val colors = cmColors
    
    val bgColor = when {
        isCompleted -> colors.primary
        isFuture -> androidx.compose.ui.graphics.Color.Transparent
        else -> colors.surface // Missed day
    }
    
    val contentColor = when {
        isCompleted -> colors.onPrimary
        isFuture -> colors.textSecondary.copy(alpha = 0.3f)
        else -> colors.textPrimary
    }
    
    val borderColor = when {
        isToday -> colors.secondary
        !isCompleted && !isFuture -> colors.textSecondary.copy(alpha = 0.2f)
        else -> androidx.compose.ui.graphics.Color.Transparent
    }
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = if (isToday || (!isCompleted && !isFuture)) 2.dp else 0.dp,
                color = borderColor,
                shape = CircleShape
            )
            .soundClickable(enabled = !isFuture, onClick = onClick)
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
    }
}

@Composable
private fun LegendItem(
    color: androidx.compose.ui.graphics.Color, 
    label: String, 
    isOutlined: Boolean = false,
    isToday: Boolean = false
) {
    val colors = cmColors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(if (isOutlined && !isToday) androidx.compose.ui.graphics.Color.Transparent else if (isToday) colors.background else color)
                .border(
                    width = 2.dp, 
                    color = color, 
                    shape = CircleShape
                )
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
    }
}
