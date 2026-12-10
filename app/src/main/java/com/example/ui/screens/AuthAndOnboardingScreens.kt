package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.R
import com.example.data.AppExperienceMode
import com.example.data.firebase.GoalType
import com.example.data.firebase.PreferredMode
import com.example.data.firebase.onGoogleSignInClicked
import com.example.domain.CurriculumCatalog
import com.example.domain.TrackCategory
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOptionCard
import com.example.ui.components.WorkspaceThemeMiniPreview
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldShadow
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.FocusTealShadow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessMint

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
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Hardware spec status line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(SuccessMint)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "CODEHOP // v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "10 TRACKS · OFFLINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(20.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mascot_welcome_1796825070106),
                            contentDescription = "Byte the coding frog mascot leaping across stepping stones",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(196.dp)
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    // Editorial asymmetric typographic block
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "CodeHop",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(EmeraldPrimary)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Train CS first principles without autocomplete crutches.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "3-minute invariant drills, memory traces, and code audits built for engineers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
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

                    // Single primary accent CTA
                    Tactile3DButton(
                        text = "START TRAINING OFFLINE",
                        onClick = onDemoLogin,
                        containerColor = EmeraldPrimary,
                        shadowColor = EmeraldShadow,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "demo_login_button"
                    )

                    Spacer(Modifier.height(10.dp))

                    // Quiet monochrome secondary action (zero competing loud colors)
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onSurface,
                            strokeWidth = 2.dp,
                            modifier = Modifier
                                .padding(vertical = 12.dp)
                                .size(24.dp)
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("google_sign_in_button")
                                .clickable(role = Role.Button) {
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
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "SYNC WITH GOOGLE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Offline mode stores progress on this device. Connect Google anytime to sync.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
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

    val activeAccent = if (step == 2 && selectedExperienceMode == AppExperienceMode.GOAL_FOCUS) {
        FocusTeal
    } else {
        EmeraldPrimary
    }
    val activeShadow = if (step == 2 && selectedExperienceMode == AppExperienceMode.GOAL_FOCUS) {
        FocusTealShadow
    } else {
        EmeraldShadow
    }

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
                        Spacer(Modifier.width(4.dp))
                    }

                    // 3-segment machined hardware progress indicator
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(3) { idx ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (idx <= step) activeAccent
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} · 0${step + 1}/03",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(4.dp))
                    TextButton(
                        enabled = !isSaving,
                        onClick = {
                            onFinish(
                                initialDisplayName,
                                selectedTrackId,
                                selectedGoal,
                                dailyMinutes,
                                preferredMode,
                                selectedExperienceMode
                            )
                        },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = "SKIP",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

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
                                    text = "STEP 01 // FOCUS GOAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Why are you training?",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Optional quick setup — tap Skip anytime to jump straight in with defaults.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(20.dp))
                                GoalType.entries.forEach { goal ->
                                    TactileOptionCard(
                                        selected = selectedGoal == goal,
                                        onClick = { selectedGoal = goal },
                                        accentColor = MaterialTheme.colorScheme.onSurface,
                                        testTag = "goal_option_${goal.name}",
                                        modifier = Modifier.padding(bottom = 10.dp)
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
                                                    tint = activeAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            1 -> {
                                Text(
                                    text = "STEP 02 // STARTING TRACK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Pick your first track",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "All 10 tracks are unlocked from day one. Switch tracks anytime from the header.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(16.dp))

                                TrackCategory.entries.forEach { cat ->
                                    Text(
                                        text = cat.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
                                    )
                                    CurriculumCatalog.tracksForCategory(cat).forEach { track ->
                                        val isSelected = selectedTrackId == track.id
                                        TactileOptionCard(
                                            selected = isSelected,
                                            onClick = { selectedTrackId = track.id },
                                            accentColor = MaterialTheme.colorScheme.onSurface,
                                            testTag = "track_pick_${track.id}",
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant,
                                                    modifier = Modifier.size(38.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = track.shortBadge,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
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
                                    text = "STEP 03 // CADENCE & MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Tune your workspace",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Set your daily session length and whether you want arcade games or calm goal focus.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(18.dp))

                                Text(
                                    text = "DAILY FOCUS COMMITMENT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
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
                                            accentColor = MaterialTheme.colorScheme.onSurface,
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
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                AppExperienceMode.entries.forEach { expMode ->
                                    val isSelected = selectedExperienceMode == expMode
                                    val modeAccent = if (expMode == AppExperienceMode.GOAL_FOCUS) FocusTeal else EmeraldPrimary
                                    TactileOptionCard(
                                        selected = isSelected,
                                        onClick = { selectedExperienceMode = expMode },
                                        accentColor = modeAccent,
                                        modifier = Modifier.padding(bottom = 10.dp),
                                        testTag = "exp_mode_pick_${expMode.name}"
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            WorkspaceThemeMiniPreview(
                                                mode = expMode,
                                                selected = isSelected,
                                                modifier = Modifier
                                                    .width(82.dp)
                                                    .height(94.dp)
                                            )
                                            Spacer(Modifier.width(12.dp))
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
                                            if (isSelected) {
                                                Spacer(Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = modeAccent,
                                                    modifier = Modifier.size(20.dp)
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
                        isSaving -> "INITIALIZING WORKSPACE..."
                        step == 0 -> "CHOOSE MY TRACK"
                        step == 1 -> "TUNE WORKSPACE"
                        selectedExperienceMode == AppExperienceMode.GOAL_FOCUS -> "ENTER GOAL FOCUS"
                        else -> "OPEN MY LEARNING PATH"
                    },
                    enabled = !isSaving,
                    containerColor = activeAccent,
                    shadowColor = activeShadow,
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
