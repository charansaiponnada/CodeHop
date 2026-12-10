package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.AppExperienceMode
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CloudMuted
import com.example.ui.theme.CloudText
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FocusBorder
import com.example.ui.theme.FocusCanvas
import com.example.ui.theme.FocusLightCanvas
import com.example.ui.theme.FocusLightSurfaceVariant
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.FocusTeal
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SnowCanvas
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SurfaceVariantLight

/**
 * Compact miniature UI wireframe preview contrasting Full Arcade (Signal Orange + arcade modules)
 * against Goal Focus (Glacier Cyan + calm distraction-free canvas).
 */
@Composable
fun WorkspaceThemeMiniPreview(
    mode: AppExperienceMode,
    selected: Boolean,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme()
) {
    val isFocus = mode == AppExperienceMode.GOAL_FOCUS

    val canvasColor = when {
        isFocus && darkTheme -> FocusCanvas
        isFocus -> FocusLightCanvas
        darkTheme -> MidnightCanvas
        else -> SnowCanvas
    }
    val cardColor = when {
        isFocus && darkTheme -> FocusSurface
        darkTheme -> MidnightSurface
        else -> PureWhite
    }
    val subtleFill = when {
        darkTheme -> FocusBorder
        isFocus -> FocusLightSurfaceVariant
        else -> SurfaceVariantLight
    }
    val borderColor = when {
        selected && isFocus -> FocusTeal
        selected -> EmeraldPrimary
        isFocus && darkTheme -> FocusBorder
        darkTheme -> MidnightBorder
        else -> SoftBorder
    }
    val innerHairline = when {
        isFocus && darkTheme -> FocusBorder
        darkTheme -> MidnightBorder
        else -> SoftBorder
    }
    val inkMain = if (darkTheme) CloudText else InkPrimary
    val inkMuted = if (darkTheme) CloudMuted else InkSecondary
    val accent = if (isFocus) FocusTeal else EmeraldPrimary

    val previewDescription = if (isFocus) {
        "Goal Focus theme preview showing calm Glacier Cyan single-track layout"
    } else {
        "Full Arcade theme preview showing Signal Orange workspace with arcade games"
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = canvasColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .testTag("theme_mini_preview_${mode.name}")
            .semantics { contentDescription = previewDescription }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Mini top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Box(
                        modifier = Modifier
                            .width(if (isFocus) 22.dp else 18.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(inkMain.copy(alpha = 0.72f))
                    )
                }

                if (isFocus) {
                    // Calm minimal focus badge tick
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accent.copy(alpha = 0.35f))
                    )
                } else {
                    // Arcade telemetry pills (streak + gems)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(AmberGold)
                        )
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(CobaltPrimary)
                        )
                    }
                }
            }

            // 2. Main content block
            if (isFocus) {
                // Goal Focus: spacious calm single-goal card + breathing indicator
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = cardColor,
                    border = BorderStroke(0.75.dp, innerHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.72f)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(inkMain.copy(alpha = 0.78f))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.46f)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(inkMuted.copy(alpha = 0.45f))
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(accent)
                        )
                    }
                }

                // Single quiet goal-progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(subtleFill)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accent.copy(alpha = 0.7f))
                    )
                }
            } else {
                // Full Arcade: hero card + 3 arcade game tiles
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = cardColor,
                    border = BorderStroke(0.75.dp, innerHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.65f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(inkMain.copy(alpha = 0.8f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(accent)
                        )
                    }
                }

                // 3-tile arcade game shelf preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(3) { idx ->
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = cardColor,
                            border = BorderStroke(0.75.dp, innerHairline),
                            modifier = Modifier
                                .weight(1f)
                                .height(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(3.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(3.5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (idx) {
                                                0 -> accent
                                                1 -> CobaltPrimary
                                                else -> AmberGold
                                            }
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .height(2.dp)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(inkMuted.copy(alpha = 0.5f))
                                )
                            }
                        }
                    }
                }
            }

            // 3. Mini bottom navigation bar (3 tabs in Focus, 4 tabs in Full Arcade)
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = cardColor,
                border = BorderStroke(0.75.dp, innerHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabCount = if (isFocus) 3 else 4
                    repeat(tabCount) { index ->
                        Box(
                            modifier = Modifier
                                .width(if (index == 0) 10.dp else 5.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(
                                    if (index == 0) accent else inkMuted.copy(alpha = 0.45f)
                                )
                        )
                    }
                }
            }
        }
    }
}
