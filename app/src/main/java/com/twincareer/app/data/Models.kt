package com.twincareer.app.data

enum class MainTab(val title: String, val badgeIndex: Int) {
    TWIN("Twin", 1),
    MARKET("Market", 2),
    SPRINT("Sprint", 3),
    CAREER("Career", 4),
}

enum class AiProviderPreset(
    val displayName: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
) {
    OPENAI("OpenAI", "https://api.openai.com/v1", "gpt-4o-mini"),
    GROQ("Groq Cloud", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
    GEMINI("Google Gemini", "https://generativelanguage.googleapis.com/v1beta/openai", "gemini-2.0-flash"),
    CUSTOM("Custom Endpoint", "http://10.0.2.2:11434/v1", "llama3.1"),
}

data class AiProviderConfig(
    val preset: AiProviderPreset = AiProviderPreset.OPENAI,
    val apiKey: String = "",
    val baseUrl: String = AiProviderPreset.OPENAI.defaultBaseUrl,
    val model: String = AiProviderPreset.OPENAI.defaultModel,
) {
    val isLiveConfigured: Boolean
        get() = apiKey.trim().length >= 8
}

data class ProjectItem(
    val name: String,
    val tech: String,
    val bullets: List<String>,
)

data class DigitalTwin(
    val name: String,
    val institution: String,
    val degree: String,
    val gpa: String,
    val experienceLevel: String,
    val strengthsSummary: String,
    val coreCompetencies: List<String>,
    val theoreticalFoundations: List<String>,
    val coursework: List<String>,
    val projects: List<ProjectItem>,
)

data class JobOpportunity(
    val id: String,
    val title: String,
    val company: String,
    val city: String,
    val cityDisplay: String,
    val salaryPkr: String,
    val workMode: String,
    val description: String,
    val requiredSkills: List<String>,
    val niceToHave: List<String> = emptyList(),
)

data class MatchResult(
    val matchScore: Int,
    val matchedSkills: List<String>,
    val missingSkills: List<String>,
    val matchVerdict: String,
    val gapAnalysis: String,
    val hiringManagerNote: String,
)

data class SprintMilestone(
    val id: String,
    val dayTag: String,
    val focusArea: String,
    val keySkill: String,
    val tasks: List<String>,
    val deliverable: String,
)

data class MicroProject(
    val title: String,
    val businessContext: String,
    val architectureHighlights: List<String>,
    val githubRepoName: String,
)

data class SprintRoadmap(
    val sprintTitle: String,
    val sprintObjective: String,
    val dailyPlan: List<SprintMilestone>,
    val microProject: MicroProject,
)

data class BehavioralQuestion(
    val question: String,
    val competency: String,
    val starGuide: String,
)

data class TechnicalQuestion(
    val question: String,
    val stackFocus: String,
    val modelAnswerHighlights: String,
)

data class InterviewDrill(
    val behavioralQuestions: List<BehavioralQuestion>,
    val technicalQuestions: List<TechnicalQuestion>,
)

data class EngineResult<T>(
    val data: T,
    val fromLiveLlm: Boolean,
    val notice: String? = null,
)

data class PdfExtractionResult(
    val ok: Boolean,
    val text: String,
    val pageCount: Int,
    val warning: String? = null,
)

data class RoleMatchRank(
    val job: JobOpportunity,
    val matchScore: Int,
    val matchedCount: Int,
    val missingCount: Int,
    val verdict: String,
)

data class StudentVaultSnapshot(
    val selectedJobId: String = "job_2",
    val customJob: JobOpportunity? = null,
    val digitalTwin: DigitalTwin? = null,
    val extractedRawText: String = "",
    val matchResult: MatchResult? = null,
    val baseMatchScoreBeforeSprint: Int? = null,
    val sprintRoadmap: SprintRoadmap? = null,
    val completedMilestoneIds: Set<String> = emptySet(),
    val sprintAcquiredSkills: Set<String> = emptySet(),
    val tailoredResumeMarkdown: String? = null,
    val interviewDrill: InterviewDrill? = null,
    val practicedQuestionKeys: Set<String> = emptySet(),
)
