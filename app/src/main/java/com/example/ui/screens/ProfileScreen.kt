package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.firebase.GoalType
import com.example.data.firebase.PreferredMode
import com.example.domain.CurriculumCatalog
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOptionCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltShadow
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VioletPrimary
import com.example.ui.viewmodel.CodeHopDashboardData

@Composable
fun ProfileScreen(
    data: CodeHopDashboardData,
    isDemoMode: Boolean,
    isSaving: Boolean,
    onBuyStreakFreeze: () -> Unit,
    onUpdatePersonalization: (String, String, GoalType, Long, PreferredMode) -> Unit,
    onSignOut: () -> Unit
) {
    val profile = data.profile
    var showPrefsEditor by remember { mutableStateOf(false) }
    var editGoal by remember(profile.goalType) { mutableStateOf(GoalType.fromRaw(profile.goalType)) }
    var editMinutes by remember(profile.dailyMinutes) { mutableLongStateOf(profile.dailyMinutes) }
    var editMode by remember(profile.preferredMode) { mutableStateOf(PreferredMode.fromRaw(profile.preferredMode)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Identity & League Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.displayName.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = PureWhite
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = VioletPrimary.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = "League",
                                        tint = VioletPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (isDemoMode) "${data.league.title} · MVP Demo" else data.league.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = VioletPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4 Core Arcade Metrics
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileStatTile(
                            icon = Icons.Default.LocalFireDepartment,
                            value = "${profile.streakDays}d",
                            label = "Day Streak",
                            tint = AmberGold,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            icon = Icons.Default.Star,
                            value = "${profile.xp}",
                            label = "Total XP",
                            tint = EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileStatTile(
                            icon = Icons.Default.SelfImprovement,
                            value = "${profile.focusMinutesTotal}m",
                            label = "Focus Sprints",
                            tint = FocusTeal,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            icon = Icons.Default.Bolt,
                            value = "${profile.blitzBestScore}",
                            label = "Blitz High Score",
                            tint = CobaltPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Streak Freeze Vault
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, CobaltPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AcUnit,
                            contentDescription = "Streak Freeze",
                            tint = CobaltPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Streak Freezes (${profile.streakFreezes})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Protect your habit streak for 30 Gems",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Tactile3DButton(
                            text = "30 GEMS",
                            containerColor = CobaltPrimary,
                            shadowColor = CobaltShadow,
                            height = 40.dp,
                            enabled = profile.gems >= 30L,
                            onClick = onBuyStreakFreeze,
                            modifier = Modifier.width(104.dp),
                            testTag = "buy_streak_freeze_btn"
                        )
                    }
                }
            }

            // Personalization Settings Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Personalization",
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Personalization",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            OutlinedButton(
                                onClick = { showPrefsEditor = !showPrefsEditor },
                                modifier = Modifier.testTag("toggle_prefs_editor")
                            ) {
                                Text(if (showPrefsEditor) "Close" else "Edit")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${GoalType.fromRaw(profile.goalType).label} · ${profile.dailyMinutes}m/day · ${PreferredMode.fromRaw(profile.preferredMode).label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (showPrefsEditor) {
                            Spacer(Modifier.height(14.dp))
                            Text("GOAL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            GoalType.entries.forEach { g ->
                                TactileOptionCard(
                                    selected = editGoal == g,
                                    onClick = { editGoal = g },
                                    accentColor = EmeraldPrimary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    Text(g.label, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("DAILY FOCUS TARGET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3L, 5L, 10L, 15L).forEach { m ->
                                    TactileOptionCard(
                                        selected = editMinutes == m,
                                        onClick = { editMinutes = m },
                                        accentColor = CobaltPrimary,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Text("${m}m", style = MaterialTheme.typography.titleSmall)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("BEST MODE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            PreferredMode.entries.forEach { pm ->
                                TactileOptionCard(
                                    selected = editMode == pm,
                                    onClick = { editMode = pm },
                                    accentColor = VioletPrimary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    Text(pm.label, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Tactile3DButton(
                                text = if (isSaving) "SAVING..." else "SAVE PREFERENCES",
                                enabled = !isSaving,
                                onClick = {
                                    onUpdatePersonalization(
                                        profile.displayName,
                                        profile.activeTrackId,
                                        editGoal,
                                        editMinutes,
                                        editMode
                                    )
                                    showPrefsEditor = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "save_prefs_button"
                            )
                        }
                    }
                }
            }

            // 9-Track Mastery Overview
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Track Mastery (9 Tracks)",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(12.dp))
                        val completed = data.lessonProgress.keys
                        CurriculumCatalog.allTracks.forEach { tr ->
                            val lessons = tr.units.flatMap { it.lessons }
                            val done = lessons.count { it.id in completed }
                            val frac = if (lessons.isEmpty()) 0f else done.toFloat() / lessons.size.toFloat()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                            ) {
                                Text(
                                    text = tr.shortBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tr.accentColor,
                                    modifier = Modifier.width(42.dp)
                                )
                                LinearProgressIndicator(
                                    progress = { frac },
                                    color = tr.accentColor,
                                    trackColor = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "$done/${lessons.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Sign Out
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.5.dp, CoralError.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = CoralError,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isDemoMode) "Exit Demo / Switch Account" else "Sign Out",
                        style = MaterialTheme.typography.labelLarge,
                        color = CoralError
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
