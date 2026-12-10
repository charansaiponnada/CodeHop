package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppAppearanceMode
import com.example.data.AppAppearanceStore
import com.example.data.AppExperienceMode
import com.example.data.LocalHabitStore
import com.example.data.firebase.ProgressRepository
import com.example.data.firebase.UiState
import com.example.data.firebase.signOut
import com.example.domain.CurriculumCatalog
import com.example.domain.CurriculumUnit
import com.example.domain.Exercise
import com.example.domain.LessonNode
import com.example.domain.RecommendationKind
import com.example.ui.components.Tactile3DButton
import com.example.ui.screens.ActiveFocusSprintScreen
import com.example.ui.screens.AiCodeAuditArenaScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BigOPlaygroundScreen
import com.example.ui.screens.BrainPuzzleTab
import com.example.ui.screens.BrainPuzzlesScreen
import com.example.ui.screens.FocusHubScreen
import com.example.ui.screens.FocusScope
import com.example.ui.screens.GroundUpLabScreen
import com.example.ui.screens.HomePathScreen
import com.example.ui.screens.InvariantTowerScreen
import com.example.ui.screens.LessonMode
import com.example.ui.screens.LessonRunnerScreen
import com.example.ui.screens.OnboardingFlowScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TimedBlitzScreen
import com.example.ui.theme.CodeHopTheme
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.CodeHopViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appearanceStore = AppAppearanceStore(applicationContext)
        setContent {
            val appearanceMode by appearanceStore.mode.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (appearanceMode) {
                AppAppearanceMode.LIGHT -> false
                AppAppearanceMode.DARK -> true
                AppAppearanceMode.SYSTEM -> systemDark
            }

            DisposableEffect(useDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            CodeHopTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ) {
                    CodeHopRoot(
                        appearanceMode = appearanceMode,
                        useDarkTheme = useDarkTheme,
                        onSelectAppearanceMode = { appearanceStore.setMode(it) }
                    )
                }
            }
        }
    }
}

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    LEARN("Learn", Icons.Filled.Explore, Icons.Outlined.Explore),
    FOCUS("Focus", Icons.Filled.SelfImprovement, Icons.Outlined.SelfImprovement),
    PRACTICE("Practice", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

private sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data class LessonSession(
        val title: String,
        val lessonNode: LessonNode?,
        val bossUnit: CurriculumUnit? = null,
        val exercises: List<Exercise>,
        val mode: LessonMode
    ) : ActiveOverlay

    data class FocusSession(
        val durationMinutes: Int,
        val scope: FocusScope,
        val strictZen: Boolean
    ) : ActiveOverlay

    data class BlitzSession(
        val durationSeconds: Int,
        val trackFilterId: String?
    ) : ActiveOverlay

    data object MachineLab : ActiveOverlay
    data object AuditArena : ActiveOverlay
    data object BigOLab : ActiveOverlay
    data object InvariantTower : ActiveOverlay
    data class BrainPuzzles(val initialTab: BrainPuzzleTab = BrainPuzzleTab.WORDLE) : ActiveOverlay
}

@Composable
private fun CodeHopRoot(
    appearanceMode: AppAppearanceMode,
    useDarkTheme: Boolean,
    onSelectAppearanceMode: (AppAppearanceMode) -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isDemoActive by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isDemoActive = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    when {
        currentUser != null -> {
            val uid = currentUser!!.uid
            key(uid) {
                CodeHopSessionApp(
                    sessionKey = uid,
                    isDemoMode = false,
                    appearanceMode = appearanceMode,
                    useDarkTheme = useDarkTheme,
                    onSelectAppearanceMode = onSelectAppearanceMode,
                    onExitSession = { /* Handled by signOut listener */ }
                )
            }
        }

        isDemoActive -> {
            key(com.example.data.DemoLocalRepository.DEMO_UID) {
                CodeHopSessionApp(
                    sessionKey = com.example.data.DemoLocalRepository.DEMO_UID,
                    isDemoMode = true,
                    appearanceMode = appearanceMode,
                    useDarkTheme = useDarkTheme,
                    onSelectAppearanceMode = onSelectAppearanceMode,
                    onExitSession = { isDemoActive = false }
                )
            }
        }

        else -> {
            AuthScreen(
                onDemoLogin = { isDemoActive = true },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    }
}

@Composable
private fun CodeHopSessionApp(
    sessionKey: String,
    isDemoMode: Boolean,
    appearanceMode: AppAppearanceMode,
    useDarkTheme: Boolean,
    onSelectAppearanceMode: (AppAppearanceMode) -> Unit,
    onExitSession: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: CodeHopViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val repo = if (isDemoMode) {
                    com.example.data.DemoLocalRepository(context.applicationContext)
                } else {
                    ProgressRepository(context.applicationContext)
                }
                val habitStore = LocalHabitStore(context.applicationContext, sessionKey)
                CodeHopViewModel(repo, habitStore)
            }
        }
    )

    val dashboardUiState by vm.dashboardState.collectAsStateWithLifecycle()
    val habitState by vm.habitState.collectAsStateWithLifecycle()
    val transientMessage by vm.transientMessage.collectAsStateWithLifecycle()
    val isSaving by vm.isSaving.collectAsStateWithLifecycle()

    val isFocusMode = habitState.experienceMode == AppExperienceMode.GOAL_FOCUS
    val visibleTabs = remember(isFocusMode) {
        if (isFocusMode) {
            listOf(MainTab.LEARN, MainTab.FOCUS, MainTab.PROFILE)
        } else {
            MainTab.entries
        }
    }

    var currentTab by remember { mutableStateOf(MainTab.LEARN) }
    var activeOverlay by remember { mutableStateOf<ActiveOverlay>(ActiveOverlay.None) }

    LaunchedEffect(isFocusMode) {
        if (isFocusMode && currentTab == MainTab.PRACTICE) {
            currentTab = MainTab.LEARN
        }
    }

    LaunchedEffect(transientMessage) {
        val msg = transientMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearMessage()
        }
    }

    CodeHopTheme(darkTheme = useDarkTheme, focusTheme = isFocusMode) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
    when (val state = dashboardUiState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = EmeraldPrimary, modifier = Modifier.size(38.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Syncing your first-principles path...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Cloud Sync Paused",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Tactile3DButton(
                        text = "RETRY SYNC",
                        onClick = { vm.retryBootstrap() },
                        testTag = "retry_sync_button"
                    )
                }
            }
        }

        is UiState.Success -> {
            val data = state.data

            if (!data.profile.onboardingDone) {
                OnboardingFlowScreen(
                    initialDisplayName = data.profile.displayName,
                    isSaving = isSaving,
                    onFinish = { name, trackId, goal, mins, mode, expMode ->
                        vm.setExperienceMode(expMode)
                        vm.savePersonalization(name, trackId, goal, mins, mode, onboardingDone = true)
                    }
                )
                return@Surface
            }

            when (val overlay = activeOverlay) {
                is ActiveOverlay.LessonSession -> {
                    LessonRunnerScreen(
                        title = overlay.title,
                        lessonNode = overlay.lessonNode,
                        exercises = overlay.exercises,
                        mode = overlay.mode,
                        startingHearts = data.profile.hearts,
                        currentBuildSteps = com.example.domain.ByteWorkshopEngine.computeTotalBuildSteps(
                            data.profile,
                            habitState
                        ),
                        onExit = { activeOverlay = ActiveOverlay.None },
                        onCompleted = { xp, gems, acc, heartsLeft, refill, outcomes ->
                            vm.completeLessonSession(
                                lesson = overlay.lessonNode,
                                bossUnit = overlay.bossUnit,
                                earnedXp = xp,
                                earnedGems = gems,
                                accuracy = acc,
                                heartsRemaining = heartsLeft,
                                refillHearts = refill,
                                outcomes = outcomes
                            )
                            activeOverlay = ActiveOverlay.None
                        }
                    )
                    return@Surface
                }

                is ActiveOverlay.FocusSession -> {
                    ActiveFocusSprintScreen(
                        durationMinutes = overlay.durationMinutes,
                        scope = overlay.scope,
                        strictZen = overlay.strictZen,
                        data = data,
                        onExit = { activeOverlay = ActiveOverlay.None },
                        onComplete = { mins, xp, outcomes ->
                            vm.completeFocusSprint(mins, xp, outcomes)
                            activeOverlay = ActiveOverlay.None
                        }
                    )
                    return@Surface
                }

                is ActiveOverlay.BlitzSession -> {
                    TimedBlitzScreen(
                        durationSeconds = overlay.durationSeconds,
                        trackFilterId = overlay.trackFilterId,
                        personalBestScore = data.profile.blitzBestScore,
                        onExit = { activeOverlay = ActiveOverlay.None },
                        onComplete = { score, xp, beatGhost, outcomes ->
                            vm.completeBlitzRun(score, xp, beatGhost, outcomes)
                            activeOverlay = ActiveOverlay.None
                        }
                    )
                    return@Surface
                }

                ActiveOverlay.MachineLab -> {
                    GroundUpLabScreen(
                        onExit = { activeOverlay = ActiveOverlay.None },
                        onClaimTraceXp = { xp, simTitle ->
                            vm.claimTraceXp(xp, simTitle)
                            activeOverlay = ActiveOverlay.None
                        }
                    )
                    return@Surface
                }

                ActiveOverlay.AuditArena -> {
                    AiCodeAuditArenaScreen(
                        bestAuditStreak = habitState.auditBestStreak,
                        onExit = { activeOverlay = ActiveOverlay.None },
                        onComplete = { reviewed, bestStreak, xp ->
                            vm.completeAuditSession(reviewed, bestStreak, xp)
                            activeOverlay = ActiveOverlay.None
                        }
                    )
                    return@Surface
                }

                ActiveOverlay.BigOLab -> {
                    BigOPlaygroundScreen(
                        onExit = { activeOverlay = ActiveOverlay.None },
                        onClaimLabXp = { xp, label ->
                            vm.claimTraceXp(xp, label)
                            activeOverlay = ActiveOverlay.None
                        }
                    )
                    return@Surface
                }

                ActiveOverlay.InvariantTower -> {
                    InvariantTowerScreen(
                        activeTrackId = data.activeTrack.id,
                        activeTrackName = data.activeTrack.name,
                        currentGems = data.profile.gems,
                        currentXp = data.profile.xp,
                        habitState = habitState,
                        onBuyXpBooster = { vm.buyXpBooster() },
                        onBuyTowerArmor = { vm.buyTowerArmor() },
                        onBuyTowerScanners = { vm.buyTowerScanners() },
                        onConsumePersistentScanner = { vm.useTowerScanner() },
                        onExit = { activeOverlay = ActiveOverlay.None },
                        onCompleteRun = { floors, xp, gems, clean, outcomes ->
                            vm.completeTowerRun(floors, xp, gems, clean, outcomes)
                            activeOverlay = ActiveOverlay.None
                        }
                    )
                    return@Surface
                }

                is ActiveOverlay.BrainPuzzles -> {
                    BrainPuzzlesScreen(
                        initialTab = overlay.initialTab,
                        onExit = { activeOverlay = ActiveOverlay.None },
                        onClaimPuzzleReward = { xp, gems, title ->
                            vm.claimBrainPuzzleReward(xp, gems, title)
                        }
                    )
                    return@Surface
                }

                ActiveOverlay.None -> Unit
            }

            // Adaptive Responsive Shell: NavigationBar on Compact phones, NavigationRail on Wide screens
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 700.dp

                val launchMistakeRepair = {
                    val missedExercises = data.mistakes.mapNotNull { CurriculumCatalog.exerciseById(it.id) }
                    val queue = missedExercises.ifEmpty {
                        CurriculumCatalog.exercisesForTrack(data.activeTrack.id).take(4)
                    }
                    activeOverlay = ActiveOverlay.LessonSession(
                        title = "Mistake Vault Repair",
                        lessonNode = null,
                        exercises = queue.take(5),
                        mode = LessonMode.ADAPTIVE_REVIEW
                    )
                }

                val launchHeartRescue = {
                    val queue = CurriculumCatalog.exercisesForTrack(data.activeTrack.id).shuffled().take(3)
                    activeOverlay = ActiveOverlay.LessonSession(
                        title = "Heart Refill Rescue",
                        lessonNode = null,
                        exercises = queue,
                        mode = LessonMode.HEART_RESCUE
                    )
                }

                val launchRecommended = {
                    val rec = data.recommendation
                    when (rec.kind) {
                        RecommendationKind.MISTAKE_RESCUE -> launchMistakeRepair()
                        RecommendationKind.FORGETTING_RESCUE -> {
                            val ex = rec.targetTopicId
                                ?.let { CurriculumCatalog.exercisesForTopic(it) }
                                .orEmpty()
                                .ifEmpty { CurriculumCatalog.exercisesForTrack(rec.targetTrackId).take(4) }
                            activeOverlay = ActiveOverlay.LessonSession(
                                title = rec.title,
                                lessonNode = null,
                                exercises = ex,
                                mode = LessonMode.ADAPTIVE_REVIEW
                            )
                        }

                        RecommendationKind.NEXT_PATH_LESSON -> {
                            val lesson = rec.targetLessonId?.let { CurriculumCatalog.lessonById(it) }
                            if (lesson != null) {
                                activeOverlay = ActiveOverlay.LessonSession(
                                    title = lesson.title,
                                    lessonNode = lesson,
                                    exercises = lesson.exercises,
                                    mode = LessonMode.STANDARD_PATH
                                )
                            }
                        }

                        RecommendationKind.FOCUS_SPRINT -> {
                            activeOverlay = ActiveOverlay.FocusSession(
                                durationMinutes = rec.estimatedMinutes.coerceIn(3, 15),
                                scope = FocusScope.WEAK_SPOTS,
                                strictZen = true
                            )
                        }

                        RecommendationKind.TIMED_BLITZ -> {
                            activeOverlay = ActiveOverlay.BlitzSession(
                                durationSeconds = 60,
                                trackFilterId = null
                            )
                        }
                    }
                }

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                visibleTabs.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("nav_tab_${tab.name}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                visibleTabs.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("rail_tab_${tab.name}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                MainTab.LEARN -> HomePathScreen(
                                    data = data,
                                    habitState = habitState,
                                    soundEnabled = habitState.soundEnabled,
                                    onToggleSound = { vm.toggleSound() },
                                    onToggleExperienceMode = { vm.toggleExperienceMode() },
                                    onSwitchTrack = { vm.switchTrack(it) },
                                    onStartLesson = { lesson ->
                                        activeOverlay = ActiveOverlay.LessonSession(
                                            title = lesson.title,
                                            lessonNode = lesson,
                                            exercises = lesson.exercises,
                                            mode = LessonMode.STANDARD_PATH
                                        )
                                    },
                                    onStartBossExam = { unit ->
                                        val unitPool = unit.lessons.flatMap { it.exercises }.shuffled()
                                        val unitTrackId = unit.lessons.firstOrNull()?.trackId ?: data.activeTrack.id
                                        val bossExercises = if (unitPool.size >= 5) {
                                            unitPool.take(5)
                                        } else {
                                            (unitPool + CurriculumCatalog.exercisesForTrack(unitTrackId).shuffled())
                                                .distinctBy { it.id }
                                                .take(5)
                                        }
                                        activeOverlay = ActiveOverlay.LessonSession(
                                            title = unit.title,
                                            lessonNode = null,
                                            bossUnit = unit,
                                            exercises = bossExercises,
                                            mode = LessonMode.UNIT_BOSS
                                        )
                                    },
                                    onLaunchRecommendation = launchRecommended,
                                    onOpenInvariantTower = { activeOverlay = ActiveOverlay.InvariantTower },
                                    onOpenBrainPuzzles = { tab -> activeOverlay = ActiveOverlay.BrainPuzzles(tab) },
                                    onOpenMachineLab = { activeOverlay = ActiveOverlay.MachineLab },
                                    onOpenAuditArena = { activeOverlay = ActiveOverlay.AuditArena },
                                    onOpenBigOLab = { activeOverlay = ActiveOverlay.BigOLab },
                                    onOpenFocusSprint = { currentTab = MainTab.FOCUS },
                                    onOpenTimedBlitz = {
                                        activeOverlay = ActiveOverlay.BlitzSession(
                                            durationSeconds = 60,
                                            trackFilterId = null
                                        )
                                    },
                                    onOpenAdaptiveReview = { currentTab = MainTab.PRACTICE },
                                    onStartHeartRescue = launchHeartRescue,
                                    onRefillHeartsWithGems = { vm.refillHeartsWithGems() }
                                )

                                MainTab.FOCUS -> FocusHubScreen(
                                    data = data,
                                    habitState = habitState,
                                    customFocusIntention = habitState.customFocusIntention,
                                    onUpdateFocusIntention = { vm.updateFocusIntention(it) },
                                    onStartSprint = { mins, focusScope, zen ->
                                        activeOverlay = ActiveOverlay.FocusSession(mins, focusScope, zen)
                                    }
                                )

                                MainTab.PRACTICE -> PracticeHubScreen(
                                    data = data,
                                    towerBestFloor = habitState.towerBestFloor,
                                    xpBoosterCharges = habitState.xpBoosterCharges,
                                    onOpenInvariantTower = { activeOverlay = ActiveOverlay.InvariantTower },
                                    onOpenBrainPuzzles = { tab -> activeOverlay = ActiveOverlay.BrainPuzzles(tab) },
                                    onOpenMachineLab = { activeOverlay = ActiveOverlay.MachineLab },
                                    onOpenAuditArena = { activeOverlay = ActiveOverlay.AuditArena },
                                    onOpenBigOLab = { activeOverlay = ActiveOverlay.BigOLab },
                                    onStartBlitz = { secs, allTracks ->
                                        activeOverlay = ActiveOverlay.BlitzSession(
                                            durationSeconds = secs,
                                            trackFilterId = if (allTracks) null else data.activeTrack.id
                                        )
                                    },
                                    onStartMistakeRepair = launchMistakeRepair,
                                    onStartTopicReview = { topicId, topicName ->
                                        val ex = CurriculumCatalog.exercisesForTopic(topicId)
                                            .ifEmpty { CurriculumCatalog.exercisesForTrack(data.activeTrack.id).take(3) }
                                        activeOverlay = ActiveOverlay.LessonSession(
                                            title = "SM-2 Review: $topicName",
                                            lessonNode = null,
                                            exercises = ex,
                                            mode = LessonMode.ADAPTIVE_REVIEW
                                        )
                                    }
                                )

                                MainTab.PROFILE -> ProfileScreen(
                                    data = data,
                                    habitState = habitState,
                                    last28DayKeys = remember { vm.last28DayKeys() },
                                    badges = remember(data.profile, data.lessonProgress, habitState) {
                                        LocalHabitStore.evaluateBadges(
                                            profile = data.profile,
                                            lessonProgress = data.lessonProgress,
                                            habit = habitState
                                        )
                                    },
                                    isDemoMode = isDemoMode,
                                    isSaving = isSaving,
                                    appearanceMode = appearanceMode,
                                    onSelectAppearanceMode = onSelectAppearanceMode,
                                    onToggleSound = { vm.toggleSound() },
                                    onSelectExperienceMode = { vm.setExperienceMode(it) },
                                    onBuyStreakFreeze = { vm.buyStreakFreeze() },
                                    onUpdatePersonalization = { name, trackId, goal, mins, mode ->
                                        vm.savePersonalization(name, trackId, goal, mins, mode, onboardingDone = true)
                                    },
                                    onSignOut = {
                                        if (isDemoMode) {
                                            onExitSession()
                                        } else {
                                            signOut(credentialManager, scope)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }
    }
}
