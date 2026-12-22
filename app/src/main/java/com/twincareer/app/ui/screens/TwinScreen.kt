package com.twincareer.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twincareer.app.data.TwinCareerUiState
import com.twincareer.app.ui.components.AnimatedRadialGauge
import com.twincareer.app.ui.components.GradientActionButton
import com.twincareer.app.ui.components.SectionCard
import com.twincareer.app.ui.components.SkillPill
import com.twincareer.app.ui.theme.BrandAmber600
import com.twincareer.app.ui.theme.BrandBlue600
import com.twincareer.app.ui.theme.BrandEmerald600
import com.twincareer.app.ui.theme.BrandIndigo600
import com.twincareer.app.ui.theme.BrandSlate900
import com.twincareer.app.ui.theme.BrandTeal400
import com.twincareer.app.ui.theme.BrandTeal600
import com.twincareer.app.ui.theme.BrandTeal700

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TwinScreen(
    state: TwinCareerUiState,
    onLoadDemoPrimary: () -> Unit,
    onLoadDemoSecondary: () -> Unit,
    onPickPdf: () -> Unit,
    onPasteTranscript: (String) -> Unit,
    onAddSkill: (String) -> Unit,
    onRemoveSkill: (String) -> Unit,
    onUpdateTwinProfile: (String, String, String, String, String, String) -> Unit,
    onInspectJson: () -> Unit,
    onGoToMarket: () -> Unit,
) {
    var showAddSkillDialog by remember { mutableStateOf(false) }
    var skillDraft by remember { mutableStateOf("") }
    var showPasteSheet by remember { mutableStateOf(false) }
    var pasteDraft by remember { mutableStateOf("") }
    var showRawExtracted by remember { mutableStateOf(false) }
    var showEditTwinSheet by remember { mutableStateOf(false) }

    val twin = state.digitalTwin

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(BrandSlate900, Color(0xFF15314B), BrandTeal700)),
                        RoundedCornerShape(20.dp),
                    )
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrandTeal400.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, BrandTeal400.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = "STUDENT DIGITAL TWIN ENGINE",
                                color = Color(0xFF99F6E4),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        if (twin != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier.clickable { showEditTwinSheet = true },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text("Edit", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier.clickable { onInspectJson() },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Rounded.Code, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text("JSON", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = if (twin == null) "Build Your Verified Career Twin" else "Active Digital Twin Ready",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "Upload an academic PDF transcript/CV or 1-tap load a Pakistani CS/SE profile to map skills to Islamabad, Lahore & Rawalpindi tech roles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf("FAST-NUCES", "NUST", "GIKI", "UET", "COMSATS").forEach { uni ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.12f),
                            ) {
                                Text(
                                    text = uni,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Ingestion Actions Card
        item {
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Ingest Academic Profile", style = MaterialTheme.typography.titleMedium)

                    GradientActionButton(
                        text = "Load Demo Student (Hamza Tariq — FAST)",
                        onClick = onLoadDemoPrimary,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onPickPdf,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Upload PDF", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showPasteSheet = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Paste Text", maxLines = 1)
                        }
                    }

                    OutlinedButton(
                        onClick = onLoadDemoSecondary,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Load AI / SE Track (Ayesha Khan — NUST)")
                    }

                    state.lastPdfWarning?.let { warning ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BrandAmber600.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, BrandAmber600.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = BrandAmber600, modifier = Modifier.size(18.dp))
                                Text(warning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }

        if (twin == null) {
            item {
                SectionCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Digital Twin Empty", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Tap \"Load Demo Student\" above or upload your PDF academic transcript to unlock semantic matching, 7-day sprints, and X-Y-Z ATS resume synthesis.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            // Identity & Completeness Ring Card
            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val initials = twin.name.split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().uppercase() }
                                .ifEmpty { "ST" }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(
                                            Brush.linearGradient(listOf(BrandTeal600, BrandBlue600)),
                                            RoundedCornerShape(12.dp),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(initials, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                }
                                Column {
                                    Text(twin.name, style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        twin.institution,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }

                            Spacer(Modifier.height(4.dp))
                            Text("${twin.degree} • CGPA ${twin.gpa}", style = MaterialTheme.typography.labelLarge)
                            Text(
                                twin.experienceLevel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        AnimatedRadialGauge(
                            score = state.profileCompleteness,
                            caption = "Twin",
                            size = 92.dp,
                            strokeWidth = 9.dp,
                        )
                    }
                }
            }

            // Executive Strengths Summary
            item {
                SectionCard(
                    containerColor = BrandEmerald600.copy(alpha = 0.08f),
                    borderColor = BrandEmerald600.copy(alpha = 0.28f),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "EXECUTIVE STRENGTHS SUMMARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandEmerald600,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = twin.strengthsSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Verified Core Competencies
            item {
                SectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Verified Core Competencies", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${twin.coreCompetencies.size} skills • Tap × to remove or + to add",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            OutlinedButton(
                                onClick = { showAddSkillDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }

                        val acquiredLower = state.sprintAcquiredSkills.map { it.lowercase() }.toSet()
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            twin.coreCompetencies.forEach { skill ->
                                val isSprint = skill.lowercase() in acquiredLower
                                SkillPill(
                                    text = if (isSprint) "⚡ $skill" else "✓ $skill",
                                    containerColor = if (isSprint) BrandBlue600.copy(alpha = 0.14f) else BrandEmerald600.copy(alpha = 0.12f),
                                    contentColor = if (isSprint) BrandBlue600 else BrandEmerald600,
                                    onRemove = { onRemoveSkill(skill) },
                                )
                            }
                        }
                    }
                }
            }

            // Theoretical Foundations & Coursework
            item {
                SectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Theoretical Academic Foundations", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            twin.theoreticalFoundations.forEach { f ->
                                SkillPill(
                                    text = f,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Text("Verified Coursework", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            twin.coursework.forEach { c ->
                                SkillPill(
                                    text = c,
                                    containerColor = BrandTeal600.copy(alpha = 0.11f),
                                    contentColor = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            // Featured Academic Projects
            item {
                SectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Academic & Capstone Projects", style = MaterialTheme.typography.titleMedium)
                        twin.projects.forEach { project ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(project.name, style = MaterialTheme.typography.titleMedium)
                                    if (project.tech.isNotBlank()) {
                                        Text(
                                            text = project.tech,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandIndigo600,
                                            fontFamily = FontFamily.Monospace,
                                        )
                                    }
                                    project.bullets.forEach { b ->
                                        Text(
                                            text = "• $b",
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

            // Extracted text collapsible preview (if any)
            if (state.extractedRawText.isNotBlank()) {
                item {
                    SectionCard {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showRawExtracted = !showRawExtracted },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "Extracted Source Text (${state.extractedRawText.length} chars)",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Icon(
                                    imageVector = if (showRawExtracted) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "Toggle extracted text",
                                )
                            }
                            AnimatedVisibility(visible = showRawExtracted) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BrandSlate900,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp),
                                ) {
                                    Text(
                                        text = state.extractedRawText.take(2000),
                                        color = Color(0xFFE2E8F0),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Next Step CTA
            item {
                GradientActionButton(
                    text = "Scan Pakistani Tech Market",
                    onClick = onGoToMarket,
                    modifier = Modifier.fillMaxWidth(),
                    colors = listOf(BrandTeal600, BrandBlue600),
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp)) },
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showAddSkillDialog) {
        AlertDialog(
            onDismissRequest = { showAddSkillDialog = false },
            title = { Text("Add Verified Skill") },
            text = {
                OutlinedTextField(
                    value = skillDraft,
                    onValueChange = { skillDraft = it },
                    label = { Text("Skill(s), comma-separated") },
                    placeholder = { Text("e.g., FastAPI, Docker, GraphQL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (skillDraft.isNotBlank()) {
                            onAddSkill(skillDraft)
                            skillDraft = ""
                            showAddSkillDialog = false
                        }
                    }
                ) { Text("Add to Twin") }
            },
            dismissButton = {
                TextButton(onClick = { showAddSkillDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showPasteSheet) {
        ModalBottomSheet(onDismissRequest = { showPasteSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Paste Academic Transcript / CV Text", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = pasteDraft,
                    onValueChange = { pasteDraft = it },
                    label = { Text("Courses, GPA, Technical Skills, Projects...") },
                    minLines = 6,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                GradientActionButton(
                    text = "Build Digital Twin from Text",
                    onClick = {
                        onPasteTranscript(pasteDraft)
                        pasteDraft = ""
                        showPasteSheet = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showEditTwinSheet && twin != null) {
        var eName by remember(twin) { mutableStateOf(twin.name) }
        var eInst by remember(twin) { mutableStateOf(twin.institution) }
        var eDegree by remember(twin) { mutableStateOf(twin.degree) }
        var eGpa by remember(twin) { mutableStateOf(twin.gpa) }
        var eLevel by remember(twin) { mutableStateOf(twin.experienceLevel) }
        var eSummary by remember(twin) { mutableStateOf(twin.strengthsSummary) }

        ModalBottomSheet(onDismissRequest = { showEditTwinSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Edit Student Digital Twin", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = eName, onValueChange = { eName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = eInst, onValueChange = { eInst = it }, label = { Text("Institution") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = eDegree, onValueChange = { eDegree = it }, label = { Text("Degree") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = eGpa, onValueChange = { eGpa = it }, label = { Text("CGPA") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                }
                OutlinedTextField(value = eLevel, onValueChange = { eLevel = it }, label = { Text("Experience Standing") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = eSummary, onValueChange = { eSummary = it }, label = { Text("Executive Summary") }, minLines = 3, maxLines = 4, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                GradientActionButton(
                    text = "Save Profile Changes",
                    onClick = {
                        onUpdateTwinProfile(eName, eInst, eDegree, eGpa, eLevel, eSummary)
                        showEditTwinSheet = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
