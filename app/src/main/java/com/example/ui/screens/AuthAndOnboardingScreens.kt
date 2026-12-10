package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppExperienceMode
import com.example.data.firebase.GoalType
import com.example.data.firebase.PreferredMode
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.domain.CurriculumCatalog
import com.example.domain.TrackCategory
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOptionCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.VioletPrimary

@Composable
fun AuthScreen(
    onDemoLogin: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VioletPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "100% AI-FREE · FIRST PRINCIPLES",
                        style = MaterialTheme.typography.labelSmall,
                        color = VioletPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Image(
                    painter = painterResource(id = R.drawable.img_mascot_welcome_1796825070106),
                    contentDescription = "Byte the coding frog mascot leaping across stepping stones",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(24.dp))
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "CodeHop",
                    style = MaterialTheme.typography.displayLarge,
                    color = EmeraldPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Master CS first principles in 3 minutes a day.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Hands-on drills, CS puzzles, and visual labs across 10 tracks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CoralSoft,
                        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralError,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Instant MVP Demo Login (Zero auth required, saves locally on device)
                Tactile3DButton(
                    text = "DEMO LOGIN (MVP MODE)",
                    onClick = onDemoLogin,
                    containerColor = EmeraldPrimary,
                    shadowColor = EmeraldShadow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "demo_login_button"
                )

                Spacer(Modifier.height(12.dp))

                if (isLoading) {
                    CircularProgressIndicator(
                        color = CobaltPrimary,
                        modifier = Modifier
                            .padding(vertical = 10.dp)
                            .size(28.dp)
                    )
                } else {
                    Tactile3DButton(
                        text = "SIGN IN WITH GOOGLE (CLOUD SYNC)",
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        containerColor = CobaltPrimary,
                        shadowColor = com.example.ui.theme.CobaltShadow,
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "google_sign_in_button"
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Demo Mode saves progress locally on this device. Use Google Sign-In anytime for cloud sync.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
    }
}

@Composable
private fun FeatureHighlightPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingFlowScreen(
    initialDisplayName: String,
    isSaving: Boolean,
    onFinish: (String, String, GoalType, Long, PreferredMode, AppExperienceMode) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var selectedGoal by remember { mutableStateOf(GoalType.FIRST_PRINCIPLES) }
    var selectedTrackId by remember { mutableStateOf("dsa") }
    var dailyMinutes by remember { mutableLongStateOf(5L) }
    var preferredMode by remember { mutableStateOf(PreferredMode.RECOMMENDED) }
    var selectedExperienceMode by remember { mutableStateOf(AppExperienceMode.FULL_ARCADE) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (step > 0) {
                        IconButton(
                            onClick = { step -= 1 },
                            modifier = Modifier.testTag("onboarding_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    } else {
                        Spacer(Modifier.width(12.dp))
                    }
                LinearProgressIndicator(
                    progress = { (step + 1) / 3f },
                    color = EmeraldPrimary,
                    trackColor = MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "${step + 1}/3",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(20.dp))

            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                label = "onboarding_step"
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (currentStep) {
                        0 -> {
                            Text(
                                text = "Why are you training?",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "In the AI era, strong first principles separate true engineers from autocomplete users.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(18.dp))
                            GoalType.entries.forEach { goal ->
                                TactileOptionCard(
                                    selected = selectedGoal == goal,
                                    onClick = { selectedGoal = goal },
                                    accentColor = EmeraldPrimary,
                                    testTag = "goal_option_${goal.name}",
                                    modifier = Modifier.padding(bottom = 12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = goal.label,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = goal.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (selectedGoal == goal) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = EmeraldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            Text(
                                text = "Pick your first track",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "All 10 tracks (including DSA & System Design) are unlocked from day one — switch anytime from the top bar.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))

                            TrackCategory.entries.forEach { cat ->
                                Text(
                                    text = cat.label.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
                                )
                                CurriculumCatalog.tracksForCategory(cat).forEach { track ->
                                    TactileOptionCard(
                                        selected = selectedTrackId == track.id,
                                        onClick = { selectedTrackId = track.id },
                                        accentColor = track.accentColor,
                                        testTag = "track_pick_${track.id}",
                                        modifier = Modifier.padding(bottom = 10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = track.accentColor,
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = track.shortBadge,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = track.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = track.tagline,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = "Tune your attention habit",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Short daily micro-sprints beat marathon cramming every single time.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(18.dp))

                            Text(
                                text = "DAILY FOCUS COMMITMENT",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            val targets = listOf(
                                3L to "3 min · Spark",
                                5L to "5 min · Steady",
                                10L to "10 min · Deep",
                                15L to "15 min · Flow"
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                targets.forEach { (mins, label) ->
                                    TactileOptionCard(
                                        selected = dailyMinutes == mins,
                                        onClick = { dailyMinutes = mins },
                                        accentColor = CobaltPrimary,
                                        modifier = Modifier.fillMaxWidth(0.47f),
                                        testTag = "daily_target_$mins"
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(22.dp))
                            Text(
                                text = "WORKSPACE MODE & THEME",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            AppExperienceMode.entries.forEach { expMode ->
                                TactileOptionCard(
                                    selected = selectedExperienceMode == expMode,
                                    onClick = { selectedExperienceMode = expMode },
                                    accentColor = if (expMode == AppExperienceMode.GOAL_FOCUS) FocusTeal else EmeraldPrimary,
                                    modifier = Modifier.padding(bottom = 10.dp),
                                    testTag = "exp_mode_pick_${expMode.name}"
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = expMode.label,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = expMode.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (selectedExperienceMode == expMode) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = if (expMode == AppExperienceMode.GOAL_FOCUS) FocusTeal else EmeraldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Tactile3DButton(
                text = when {
                    isSaving -> "BUILDING YOUR PATH..."
                    step < 2 -> "CONTINUE"
                    else -> "START MY FIRST-PRINCIPLES PATH"
                },
                enabled = !isSaving,
                onClick = {
                    if (step < 2) {
                        step += 1
                    } else {
                        onFinish(
                            initialDisplayName,
                            selectedTrackId,
                            selectedGoal,
                            dailyMinutes,
                            preferredMode,
                            selectedExperienceMode
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "onboarding_continue_button"
            )
        }
    }
    }
}
