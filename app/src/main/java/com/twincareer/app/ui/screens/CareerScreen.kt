package com.twincareer.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twincareer.app.data.TwinCareerUiState
import com.twincareer.app.ui.components.GradientActionButton
import com.twincareer.app.ui.components.SectionCard
import com.twincareer.app.ui.theme.BrandEmerald600
import com.twincareer.app.ui.theme.BrandIndigo600
import com.twincareer.app.ui.theme.BrandSlate900
import com.twincareer.app.ui.theme.BrandTeal600
import com.twincareer.app.ui.theme.BrandTeal700

@Composable
fun CareerScreen(
    state: TwinCareerUiState,
    onSynthesizeResume: () -> Unit,
    onCopyResume: (String) -> Unit,
    onShareResume: (String) -> Unit,
    onSaveResumeFile: () -> Unit,
    onGenerateInterview: () -> Unit,
    onTogglePracticed: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onGoToTwin: () -> Unit,
) {
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = ATS CV Tailor, 1 = Mock Interview Drill
    var showRawMarkdown by remember { mutableStateOf(false) }

    val twin = state.digitalTwin

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Career Launch Studio", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Synthesize ATS resumes using Google's X-Y-Z impact formula and practice with a timed 3+3 mock interview drill.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (twin == null) {
            item {
                SectionCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Load Your Digital Twin First", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Initialize your student profile in Twin Hub to generate tailored X-Y-Z ATS resumes and custom interview drills.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        GradientActionButton(
                            text = "Go to Twin Hub",
                            onClick = onGoToTwin,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        } else {
            // Segmented Switch: ATS Resume vs Mock Interview Drill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilterChip(
                        selected = selectedMode == 0,
                        onClick = { selectedMode = 0 },
                        label = {
                            Text(
                                text = if (state.tailoredResumeMarkdown != null) "ATS Resume ✓" else "ATS Resume Tailor",
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandTeal600,
                            selectedLabelColor = Color.White,
                        ),
                    )
                    FilterChip(
                        selected = selectedMode == 1,
                        onClick = { selectedMode = 1 },
                        label = {
                            Text(
                                text = if (state.interviewDrill != null) "Interview Drill (6)" else "Mock Interview Drill",
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandIndigo600,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            if (selectedMode == 0) {
                // =================== ATS CV TAILOR ===================
                item {
                    SectionCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Target Role: ${state.activeJob.title}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${state.activeJob.company} • ${state.activeJob.cityDisplay} • ${twin.coreCompetencies.size} verified skills included",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            GradientActionButton(
                                text = "Synthesize Tailored ATS Resume",
                                onClick = onSynthesizeResume,
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = { Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            )
                        }
                    }
                }

                val md = state.tailoredResumeMarkdown
                if (md != null) {
                    // Export Actions & Preview/Raw Toggle
                    item {
                        SectionCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { onCopyResume(md) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Copy", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onShareResume(md) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Share", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = onSaveResumeFile,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Save .md", fontSize = 12.sp)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = !showRawMarkdown,
                                        onClick = { showRawMarkdown = false },
                                        label = { Text("Formatted Resume") },
                                    )
                                    FilterChip(
                                        selected = showRawMarkdown,
                                        onClick = { showRawMarkdown = true },
                                        label = { Text("Raw Markdown") },
                                    )
                                }
                            }
                        }
                    }

                    // Rendered Resume Paper or Raw Markdown
                    item {
                        if (showRawMarkdown) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrandSlate900,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = md,
                                    color = Color(0xFFE2E8F0),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        } else {
                            FormattedResumePaper(markdown = md)
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            } else {
                // =================== MOCK INTERVIEW DRILL ===================
                item {
                    SectionCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("AI Mock Interview Coach", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Generates 3 Behavioral (STAR Method) & 3 Technical deep-dive questions tailored strictly to ${state.activeJob.title} and ${twin.name}'s projects.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            GradientActionButton(
                                text = "Generate 3 Behavioral & 3 Technical Qs",
                                onClick = onGenerateInterview,
                                modifier = Modifier.fillMaxWidth(),
                                colors = listOf(BrandIndigo600, Color(0xFF3730A3)),
                                leadingIcon = { Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            )
                        }
                    }
                }

                val drill = state.interviewDrill
                if (drill != null) {
                    // Built-In 90-Second Practice Timer & Tracker
                    item {
                        val mins = state.timerSecondsLeft / 60
                        val secs = state.timerSecondsLeft % 60
                        val timerLabel = "%d:%02d".format(mins, secs)

                        SectionCard(
                            containerColor = BrandIndigo600.copy(alpha = 0.08f),
                            borderColor = BrandIndigo600.copy(alpha = 0.3f),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        "STAR ANSWER TIMER",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandIndigo600,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = timerLabel,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        "${state.practicedQuestionKeys.size} / 6 questions practiced",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandEmerald600,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = BrandIndigo600,
                                        modifier = Modifier.clickable { onToggleTimer() },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = if (state.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                if (state.timerRunning) "Pause" else "Start",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                            )
                                        }
                                    }
                                    IconButton(onClick = onResetTimer) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer")
                                    }
                                }
                            }
                        }
                    }

                    // Part A: Behavioral Questions
                    item {
                        Text(
                            "Part A • 3 Behavioral Questions (STAR Method)",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandIndigo600,
                        )
                    }
                    itemsIndexed(drill.behavioralQuestions) { idx, bq ->
                        val qKey = "beh_$idx"
                        InterviewQuestionCard(
                            tag = "BEHAVIORAL Q${idx + 1} • ${bq.competency.uppercase()}",
                            question = bq.question,
                            hintTitle = "Show STAR Method Coaching Guide",
                            hintBody = bq.starGuide,
                            accentColor = BrandIndigo600,
                            practiced = qKey in state.practicedQuestionKeys,
                            onTogglePracticed = { onTogglePracticed(qKey) },
                        )
                    }

                    // Part B: Technical Questions
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Part B • 3 Technical Deep-Dive Questions",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandTeal700,
                        )
                    }
                    itemsIndexed(drill.technicalQuestions) { idx, tq ->
                        val qKey = "tech_$idx"
                        InterviewQuestionCard(
                            tag = "TECHNICAL Q${idx + 1} • ${tq.stackFocus.uppercase()}",
                            question = tq.question,
                            hintTitle = "Show Senior Engineer Talking Points",
                            hintBody = tq.modelAnswerHighlights,
                            accentColor = BrandTeal600,
                            practiced = qKey in state.practicedQuestionKeys,
                            onTogglePracticed = { onTogglePracticed(qKey) },
                        )
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun InterviewQuestionCard(
    tag: String,
    question: String,
    hintTitle: String,
    hintBody: String,
    accentColor: Color,
    practiced: Boolean,
    onTogglePracticed: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (practiced) BrandEmerald600.copy(alpha = 0.08f) else accentColor.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, if (practiced) BrandEmerald600.copy(alpha = 0.45f) else accentColor.copy(alpha = 0.28f)),
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (practiced) BrandEmerald600 else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (practiced) BrandEmerald600 else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.clickable { onTogglePracticed() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (practiced) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = if (practiced) "Practiced" else "Mark Done",
                            color = if (practiced) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Text(question, style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(hintTitle, style = MaterialTheme.typography.labelMedium, color = accentColor)
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "Toggle coaching guide",
                    tint = accentColor,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = hintBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(11.dp),
                    )
                }
            }
        }
    }
}

/**
 * Clean ATS Resume Paper renderer parsing Markdown headings, bold/italic spans,
 * horizontal dividers, and bullet lists cleanly (preserving A* tokens properly!).
 */
@Composable
private fun FormattedResumePaper(markdown: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            markdown.lines().forEach { rawLine ->
                val line = rawLine.trim()
                when {
                    line.isEmpty() -> Spacer(Modifier.height(2.dp))
                    line.startsWith("---") -> HorizontalDivider(color = Color(0xFFE2E8F0), modifier = Modifier.padding(vertical = 4.dp))
                    line.startsWith("# ") -> Text(
                        text = line.removePrefix("# "),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandSlate900,
                    )
                    line.startsWith("### ") || line.startsWith("## ") -> {
                        val heading = line.removePrefix("### ").removePrefix("## ")
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = heading,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            color = BrandTeal700,
                        )
                        HorizontalDivider(color = BrandTeal700.copy(alpha = 0.25f))
                    }
                    line.startsWith("- ") || line.startsWith("• ") -> {
                        val content = line.removePrefix("- ").removePrefix("• ")
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("•", color = BrandTeal700, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = parseInlineStyledText(content),
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFF1E293B),
                            )
                        }
                    }
                    else -> Text(
                        text = parseInlineStyledText(line),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFF1E293B),
                    )
                }
            }
        }
    }
}

private fun parseInlineStyledText(input: String) = buildAnnotatedString {
    // Protect technical tokens like A* so they don't break italic delimiters
    val safe = input.replace(Regex("\\b([A-Za-z])\\*(?=\\s|$|[.,;:])"), "$1\uE000")
    var i = 0
    while (i < safe.length) {
        if (safe.startsWith("**", i)) {
            val end = safe.indexOf("**", i + 2)
            if (end > i + 2) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = BrandSlate900)) {
                    append(safe.substring(i + 2, end).replace('\uE000', '*'))
                }
                i = end + 2
                continue
            }
        }
        if (safe[i] == '*') {
            val end = safe.indexOf('*', i + 1)
            if (end > i + 1) {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = Color(0xFF475569))) {
                    append(safe.substring(i + 1, end).replace('\uE000', '*'))
                }
                i = end + 1
                continue
            }
        }
        append(if (safe[i] == '\uE000') '*' else safe[i])
        i++
    }
}
