package com.twincareer.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twincareer.app.data.AiEngine
import com.twincareer.app.data.CatalogData
import com.twincareer.app.data.JobOpportunity
import com.twincareer.app.data.TwinCareerUiState
import com.twincareer.app.ui.components.AnimatedRadialGauge
import com.twincareer.app.ui.components.GradientActionButton
import com.twincareer.app.ui.components.SectionCard
import com.twincareer.app.ui.components.SkillPill
import com.twincareer.app.ui.theme.BrandBlue600
import com.twincareer.app.ui.theme.BrandEmerald600
import com.twincareer.app.ui.theme.BrandRose600
import com.twincareer.app.ui.theme.BrandTeal600
import com.twincareer.app.ui.theme.BrandTeal700

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarketScreen(
    state: TwinCareerUiState,
    onSelectCityFilter: (String) -> Unit,
    onSelectJob: (String) -> Unit,
    onUpdateCustomJob: (String, String, String, String, String) -> Unit,
    onRunMatch: () -> Unit,
    onGoToSprint: () -> Unit,
) {
    val cities = listOf("All", "Islamabad", "Lahore", "Rawalpindi", "Custom")
    val filteredJobs = remember(state.cityFilter) {
        if (state.cityFilter == "Custom") emptyList()
        else CatalogData.localMarketCatalog.filter {
            state.cityFilter == "All" || it.city.equals(state.cityFilter, ignoreCase = true)
        }
    }

    var cTitle by remember(state.customJob.title) { mutableStateOf(state.customJob.title) }
    var cCompany by remember(state.customJob.company) { mutableStateOf(state.customJob.company) }
    var cCity by remember(state.customJob.cityDisplay) { mutableStateOf(state.customJob.cityDisplay) }
    var cSkills by remember(state.customJob.requiredSkills) { mutableStateOf(state.customJob.requiredSkills.joinToString(", ")) }
    var cDesc by remember(state.customJob.description) { mutableStateOf(state.customJob.description) }
    var showRoleComparison by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Pakistani Tech Market Radar", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Select an entry-level role in Islamabad, Lahore or Rawalpindi — or paste a custom JD — to run semantic gap analysis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // City Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cities) { city ->
                    val selected = state.cityFilter == city
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCityFilter(city) },
                        label = {
                            Text(
                                text = when (city) {
                                    "All" -> "All Cities (${CatalogData.localMarketCatalog.size})"
                                    "Custom" -> "Custom JD"
                                    else -> city
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandTeal600,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        // Run Matcher CTA pinned prominently above role cards for 1-tap access
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GradientActionButton(
                    text = "Match Selected: ${state.activeJob.title}",
                    onClick = onRunMatch,
                    modifier = Modifier.fillMaxWidth(),
                    colors = listOf(BrandTeal600, BrandTeal700),
                    leadingIcon = { Icon(Icons.Rounded.Radar, contentDescription = null, modifier = Modifier.size(19.dp)) },
                )
                if (state.digitalTwin != null) {
                    OutlinedButton(
                        onClick = { showRoleComparison = !showRoleComparison },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.BarChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (showRoleComparison) "Hide All-Roles Comparison"
                            else "Compare All ${CatalogData.localMarketCatalog.size} Pakistani Roles"
                        )
                    }
                }
            }
        }

        if (showRoleComparison && state.digitalTwin != null) {
            item {
                val rankings = state.allRoleRankings
                SectionCard(borderColor = BrandBlue600.copy(alpha = 0.35f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Best-Fit Role Radar", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tap any role below to select it and run full gap analysis.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        rankings.forEachIndexed { idx, rank ->
                            val best = idx == 0
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (best) BrandEmerald600.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (best) BrandEmerald600.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectCityFilter("All")
                                        onSelectJob(rank.job.id)
                                        onRunMatch()
                                    },
                            ) {
                                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${if (best) "★ " else "#${idx + 1} "}${rank.job.title}",
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = "${rank.matchScore}%",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (rank.matchScore >= 75) BrandEmerald600 else if (rank.matchScore >= 50) BrandTeal600 else BrandRose600,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { rank.matchScore / 100f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = if (rank.matchScore >= 75) BrandEmerald600 else if (rank.matchScore >= 50) BrandTeal600 else BrandRose600,
                                        trackColor = MaterialTheme.colorScheme.outlineVariant,
                                    )
                                    Text(
                                        text = "${rank.job.cityDisplay} • ${rank.matchedCount} matched / ${rank.missingCount} gaps${if (best) " • Best Fit" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Match Result Intelligence Dashboard (appears right at top once computed!)
        val match = state.matchResult
        if (match != null) {
            item {
                val activeJob = state.activeJob
                SectionCard(borderColor = BrandTeal600.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AnimatedRadialGauge(
                                score = match.matchScore,
                                caption = "Match",
                                size = 124.dp,
                                strokeWidth = 11.dp,
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = BrandTeal600.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = activeJob.cityDisplay,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Text(match.matchVerdict, style = MaterialTheme.typography.titleMedium)
                                LinearProgressIndicator(
                                    progress = { match.matchScore / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = if (match.matchScore >= 75) BrandEmerald600 else BrandTeal600,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                                )
                                Text(
                                    "${match.matchedSkills.size} matched • ${match.missingSkills.size} gaps identified",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Text(
                            text = match.gapAnalysis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Matched vs Missing Skills
            item {
                SectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Matched Skills (${match.matchedSkills.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandEmerald600,
                            )
                            if (match.matchedSkills.isEmpty()) {
                                Text("No direct overlaps yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    match.matchedSkills.forEach { skill ->
                                        SkillPill(
                                            text = "✓ $skill",
                                            containerColor = BrandEmerald600.copy(alpha = 0.12f),
                                            contentColor = BrandEmerald600,
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Identified Skill Gaps (${match.missingSkills.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandRose600,
                            )
                            if (match.missingSkills.isEmpty()) {
                                SkillPill(
                                    text = "Zero Skill Gaps — Interview Ready!",
                                    containerColor = BrandEmerald600.copy(alpha = 0.14f),
                                    contentColor = BrandEmerald600,
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    match.missingSkills.forEach { gap ->
                                        SkillPill(
                                            text = "✗ $gap",
                                            containerColor = BrandRose600.copy(alpha = 0.11f),
                                            contentColor = BrandRose600,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Hiring Manager Takeaway + Go to Sprint CTA
            item {
                SectionCard(
                    containerColor = BrandBlue600.copy(alpha = 0.08f),
                    borderColor = BrandBlue600.copy(alpha = 0.28f),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "PAKISTANI ECOSYSTEM HIRING MANAGER TAKEAWAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandBlue600,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(match.hiringManagerNote, style = MaterialTheme.typography.bodyMedium)
                        GradientActionButton(
                            text = "Build 7-Day Sprint to Close Gaps",
                            onClick = onGoToSprint,
                            modifier = Modifier.fillMaxWidth(),
                            colors = listOf(BrandTeal600, BrandBlue600),
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                }
            }
        }

        // Custom Job Form OR Local Catalog Cards
        if (state.cityFilter == "Custom") {
            item {
                SectionCard(borderColor = BrandBlue600.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Custom Job Description", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = cTitle,
                            onValueChange = {
                                cTitle = it
                                onUpdateCustomJob(cTitle, cCompany, cCity, cSkills, cDesc)
                            },
                            label = { Text("Role Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cCompany,
                                onValueChange = {
                                    cCompany = it
                                    onUpdateCustomJob(cTitle, cCompany, cCity, cSkills, cDesc)
                                },
                                label = { Text("Company") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                            )
                            OutlinedTextField(
                                value = cCity,
                                onValueChange = {
                                    cCity = it
                                    onUpdateCustomJob(cTitle, cCompany, cCity, cSkills, cDesc)
                                },
                                label = { Text("City / Mode") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                            )
                        }
                        OutlinedTextField(
                            value = cSkills,
                            onValueChange = {
                                cSkills = it
                                onUpdateCustomJob(cTitle, cCompany, cCity, cSkills, cDesc)
                            },
                            label = { Text("Required Skills (comma-separated)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                        OutlinedTextField(
                            value = cDesc,
                            onValueChange = {
                                cDesc = it
                                onUpdateCustomJob(cTitle, cCompany, cCity, cSkills, cDesc)
                            },
                            label = { Text("Job Description") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }
        } else {
            items(filteredJobs, key = { it.id }) { job ->
                JobOpportunityCard(
                    job = job,
                    selected = state.selectedJobId == job.id,
                    studentSkills = state.digitalTwin?.coreCompetencies,
                    onClick = { onSelectJob(job.id) },
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JobOpportunityCard(
    job: JobOpportunity,
    selected: Boolean,
    studentSkills: List<String>?,
    onClick: () -> Unit,
) {
    val overlapCount = remember(studentSkills, job.requiredSkills) {
        if (studentSkills == null) null
        else job.requiredSkills.count { AiEngine.doesStudentHaveSkill(studentSkills, it) }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BrandTeal600.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) BrandTeal600 else MaterialTheme.colorScheme.outlineVariant,
        ),
        tonalElevation = if (selected) 2.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(job.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.WorkOutline, contentDescription = null, tint = BrandTeal600, modifier = Modifier.size(14.dp))
                        Text(job.company, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
                if (selected) {
                    Surface(shape = RoundedCornerShape(999.dp), color = BrandTeal600) {
                        Text(
                            "Selected",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text(job.cityDisplay, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("•", color = MaterialTheme.colorScheme.outline)
                Text(
                    job.salaryPkr,
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandEmerald600,
                )
            }

            Text(
                text = job.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                job.requiredSkills.forEach { sk ->
                    val hasIt = studentSkills != null && AiEngine.doesStudentHaveSkill(studentSkills, sk)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (hasIt) BrandEmerald600.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (hasIt) BrandEmerald600.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                        Text(
                            text = if (hasIt) "✓ $sk" else sk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasIt) BrandEmerald600 else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (overlapCount != null) {
                Text(
                    text = "Live Twin preview: $overlapCount / ${job.requiredSkills.size} required skills already matched",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
