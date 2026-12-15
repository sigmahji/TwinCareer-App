package com.twincareer.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twincareer.app.data.SprintMilestone
import com.twincareer.app.data.TwinCareerUiState
import com.twincareer.app.ui.components.GradientActionButton
import com.twincareer.app.ui.components.SectionCard
import com.twincareer.app.ui.components.SkillPill
import com.twincareer.app.ui.theme.BrandBlue600
import com.twincareer.app.ui.theme.BrandEmerald600
import com.twincareer.app.ui.theme.BrandIndigo600
import com.twincareer.app.ui.theme.BrandSlate900
import com.twincareer.app.ui.theme.BrandTeal400
import com.twincareer.app.ui.theme.BrandTeal600
import com.twincareer.app.ui.theme.BrandTeal700

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SprintScreen(
    state: TwinCareerUiState,
    onGenerateSprint: () -> Unit,
    onToggleMilestone: (String) -> Unit,
    onCopyGitCommand: (String) -> Unit,
    onGoToTwin: () -> Unit,
    onGoToMarket: () -> Unit,
    onGoToCareer: () -> Unit,
) {
    val twin = state.digitalTwin
    val match = state.matchResult
    val roadmap = state.sprintRoadmap
    val haptic = LocalHapticFeedback.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("7-Day Micro-Sprint Roadmap", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Check off daily deliverables to inject verified skills into your Digital Twin and watch your Match % rise live.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (twin == null || match == null) {
            item {
                SectionCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (twin == null) "Initialize Digital Twin First" else "Run Market Match First",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = if (twin == null)
                                "Load the Demo Student Profile or upload your PDF in Twin Hub so we know your starting skill baseline."
                            else
                                "Select a Pakistani tech role and run the Semantic Matcher in Market Radar so we can target your exact missing skills.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        GradientActionButton(
                            text = if (twin == null) "Go to Twin Hub" else "Go to Market Radar",
                            onClick = if (twin == null) onGoToTwin else onGoToMarket,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        } else if (roadmap == null) {
            item {
                SectionCard(borderColor = BrandTeal600.copy(alpha = 0.4f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Target Role: ${state.activeJob.title}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Identified ${match.missingSkills.size} missing skill gap(s): ${
                                match.missingSkills.joinToString(", ").ifEmpty { "Capstone polish" }
                            }. Ready to assemble your 7-day actionable plan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        GradientActionButton(
                            text = "Generate 7-Day Micro-Sprint",
                            onClick = onGenerateSprint,
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                }
            }
        } else {
            // Gamified Progress Banner
            item {
                val total = roadmap.dailyPlan.size.coerceAtLeast(1)
                val done = roadmap.dailyPlan.count { it.id in state.completedMilestoneIds }
                val progress by animateFloatAsState(targetValue = done.toFloat() / total.toFloat(), label = "sprintBar")
                val pct = (done * 100) / total

                SectionCard(borderColor = BrandTeal600.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(shape = RoundedCornerShape(999.dp), color = BrandTeal600.copy(alpha = 0.14f)) {
                                        Text(
                                            "ACTIVE SPRINT",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        )
                                    }
                                    if (state.matchBoostDelta > 0) {
                                        Surface(shape = RoundedCornerShape(999.dp), color = BrandEmerald600) {
                                            Text(
                                                "+${state.matchBoostDelta}% Match Boost",
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                                Text(roadmap.sprintTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    roadmap.sprintObjective,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandTeal600.copy(alpha = 0.12f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("$pct%", style = MaterialTheme.typography.titleLarge, color = BrandTeal700)
                                    Text("Done", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = BrandEmerald600,
                            trackColor = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }

            // Live Acquired Skills Strip
            item {
                SectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Live Skills Added to Digital Twin (${state.sprintAcquiredSkills.size})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (state.sprintAcquiredSkills.isEmpty()) {
                            Text(
                                "Check any milestone below to verify the skill into your Digital Twin & raise your Match %.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                state.sprintAcquiredSkills.forEach { sk ->
                                    SkillPill(
                                        text = "⚡ $sk",
                                        containerColor = BrandBlue600.copy(alpha = 0.14f),
                                        contentColor = BrandBlue600,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Daily Milestone Cards
            items(roadmap.dailyPlan, key = { it.id }) { milestone ->
                val checked = milestone.id in state.completedMilestoneIds
                SprintMilestoneCard(
                    milestone = milestone,
                    checked = checked,
                    onToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleMilestone(milestone.id)
                    },
                )
            }

            // Practical Micro-Project GitHub Capstone Card
            item {
                val mp = roadmap.microProject
                val gitCmd = "git init ${mp.githubRepoName} && cd ${mp.githubRepoName}"

                SectionCard(
                    containerColor = BrandIndigo600.copy(alpha = 0.06f),
                    borderColor = BrandIndigo600.copy(alpha = 0.35f),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(999.dp), color = BrandIndigo600.copy(alpha = 0.16f)) {
                            Text(
                                "GITHUB CAPSTONE MICRO-PROJECT",
                                color = BrandIndigo600,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Text(mp.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            mp.businessContext,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Text("Architecture Checklist", style = MaterialTheme.typography.labelLarge)
                        mp.architectureHighlights.forEach { item ->
                            Text("• $item", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BrandSlate900,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = gitCmd,
                                    color = BrandTeal400,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(onClick = { onCopyGitCommand(gitCmd) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy git command", tint = Color.White, modifier = Modifier.size(17.dp))
                                }
                            }
                        }

                        GradientActionButton(
                            text = "Tailor ATS Resume with Sprint Skills",
                            onClick = onGoToCareer,
                            modifier = Modifier.fillMaxWidth(),
                            colors = listOf(BrandTeal600, BrandIndigo600),
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SprintMilestoneCard(
    milestone: SprintMilestone,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    var expanded by remember { mutableStateOf(true) }
    val bgColor by animateColorAsState(
        targetValue = if (checked) BrandEmerald600.copy(alpha = 0.09f) else MaterialTheme.colorScheme.surface,
        label = "milestoneBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) BrandEmerald600 else MaterialTheme.colorScheme.outlineVariant,
        label = "milestoneBorder",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (checked) 1.5.dp else 1.dp, borderColor),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(checkedColor = BrandEmerald600),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = milestone.dayTag,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (checked) BrandEmerald600 else BrandTeal600,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (checked) BrandEmerald600 else BrandTeal600.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = if (checked) "✓ ${milestone.keySkill}" else "Gap: ${milestone.keySkill}",
                                color = if (checked) Color.White else MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = milestone.focusArea,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                    )
                }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = "Toggle details",
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    milestone.tasks.forEach { task ->
                        Text(
                            text = "• $task",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                    ) {
                        Text(
                            text = "Deliverable: ${milestone.deliverable}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        }
    }
}
