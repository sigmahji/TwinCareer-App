package com.twincareer.app.data

/**
 * Clean, zero-dependency Pure-Kotlin JSON Parser & Pretty Serializer.
 * Runs identically on Android runtime and pure JVM unit tests without stub issues.
 */
sealed class JsonVal {
    data class Obj(val entries: Map<String, JsonVal>) : JsonVal() {
        fun str(key: String): String? = (entries[key] as? Str)?.value
        fun num(key: String): Double? = (entries[key] as? Num)?.value
        fun intVal(key: String): Int? = (entries[key] as? Num)?.value?.toInt()
        fun boolVal(key: String): Boolean? = (entries[key] as? Bool)?.value
        fun obj(key: String): Obj? = entries[key] as? Obj
        fun arr(key: String): Arr? = entries[key] as? Arr
        fun strList(key: String): List<String> =
            arr(key)?.items?.mapNotNull { (it as? Str)?.value?.takeIf(String::isNotBlank) } ?: emptyList()
    }

    data class Arr(val items: List<JsonVal>) : JsonVal()
    data class Str(val value: String) : JsonVal()
    data class Num(val value: Double) : JsonVal()
    data class Bool(val value: Boolean) : JsonVal()
    data object Null : JsonVal()
}

object SimpleJson {
    fun escape(s: String): String = buildString(s.length + 8) {
        for (ch in s) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                else -> if (ch.code < 0x20) {
                    append("\\u%04x".format(ch.code))
                } else {
                    append(ch)
                }
            }
        }
    }

    fun stringify(value: JsonVal, pretty: Boolean = false, indent: Int = 0): String {
        val pad = if (pretty) "  ".repeat(indent) else ""
        val nextPad = if (pretty) "  ".repeat(indent + 1) else ""
        val nl = if (pretty) "\n" else ""
        val sep = if (pretty) ": " else ":"

        return when (value) {
            is JsonVal.Null -> "null"
            is JsonVal.Bool -> value.value.toString()
            is JsonVal.Num -> {
                val d = value.value
                if (d == d.toLong().toDouble()) d.toLong().toString() else d.toString()
            }
            is JsonVal.Str -> "\"${escape(value.value)}\""
            is JsonVal.Arr -> {
                if (value.items.isEmpty()) "[]"
                else value.items.joinToString(
                    prefix = "[$nl",
                    postfix = "$nl$pad]",
                    separator = ",$nl",
                ) { "$nextPad${stringify(it, pretty, indent + 1)}" }
            }
            is JsonVal.Obj -> {
                if (value.entries.isEmpty()) "{}"
                else value.entries.entries.joinToString(
                    prefix = "{$nl",
                    postfix = "$nl$pad}",
                    separator = ",$nl",
                ) { (k, v) -> "$nextPad\"${escape(k)}\"$sep${stringify(v, pretty, indent + 1)}" }
            }
        }
    }

    fun parse(input: String): JsonVal? {
        val parser = Parser(input)
        return try {
            val result = parser.parseValue()
            parser.skipWhitespace()
            if (parser.pos == input.length) result else null
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Safely parses JSON even if wrapped in markdown ```json fences or surrounding prose.
     */
    fun parseSafeObject(rawText: String?): JsonVal.Obj? {
        if (rawText.isNullOrBlank()) return null
        var cleaned = rawText.trim()
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replace(Regex("^```(?:json)?\\s*", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\s*```$"), "")
                .trim()
        }
        (parse(cleaned) as? JsonVal.Obj)?.let { return it }

        val firstBrace = cleaned.indexOf('{')
        val lastBrace = cleaned.lastIndexOf('}')
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return parse(cleaned.substring(firstBrace, lastBrace + 1)) as? JsonVal.Obj
        }
        return null
    }

    private class Parser(private val s: String) {
        var pos = 0

        fun skipWhitespace() {
            while (pos < s.length && s[pos].isWhitespace()) pos++
        }

        fun parseValue(): JsonVal {
            skipWhitespace()
            if (pos >= s.length) error("Unexpected EOF")
            return when (s[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> JsonVal.Str(parseString())
                't', 'f' -> parseBool()
                'n' -> parseNull()
                else -> parseNumber()
            }
        }

        private fun parseObject(): JsonVal.Obj {
            pos++ // '{'
            skipWhitespace()
            val map = LinkedHashMap<String, JsonVal>()
            if (pos < s.length && s[pos] == '}') {
                pos++
                return JsonVal.Obj(map)
            }
            while (true) {
                skipWhitespace()
                if (pos >= s.length || s[pos] != '"') error("Expected string key")
                val key = parseString()
                skipWhitespace()
                if (pos >= s.length || s[pos] != ':') error("Expected ':'")
                pos++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                if (pos >= s.length) error("Unterminated object")
                when (s[pos]) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return JsonVal.Obj(map)
                    }
                    else -> error("Expected ',' or '}'")
                }
            }
        }

        private fun parseArray(): JsonVal.Arr {
            pos++ // '['
            skipWhitespace()
            val list = ArrayList<JsonVal>()
            if (pos < s.length && s[pos] == ']') {
                pos++
                return JsonVal.Arr(list)
            }
            while (true) {
                list.add(parseValue())
                skipWhitespace()
                if (pos >= s.length) error("Unterminated array")
                when (s[pos]) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return JsonVal.Arr(list)
                    }
                    else -> error("Expected ',' or ']'")
                }
            }
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < s.length) {
                val c = s[pos++]
                if (c == '"') return sb.toString()
                if (c == '\\') {
                    if (pos >= s.length) error("Incomplete escape")
                    when (val esc = s[pos++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            val hex = s.substring(pos, pos + 4)
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            error("Unterminated string")
        }

        private fun parseBool(): JsonVal.Bool = when {
            s.startsWith("true", pos) -> {
                pos += 4
                JsonVal.Bool(true)
            }
            s.startsWith("false", pos) -> {
                pos += 5
                JsonVal.Bool(false)
            }
            else -> error("Invalid boolean")
        }

        private fun parseNull(): JsonVal.Null {
            if (!s.startsWith("null", pos)) error("Invalid null")
            pos += 4
            return JsonVal.Null
        }

        private fun parseNumber(): JsonVal.Num {
            val start = pos
            if (pos < s.length && s[pos] == '-') pos++
            while (pos < s.length && s[pos].isDigit()) pos++
            if (pos < s.length && s[pos] == '.') {
                pos++
                while (pos < s.length && s[pos].isDigit()) pos++
            }
            if (pos < s.length && (s[pos] == 'e' || s[pos] == 'E')) {
                pos++
                if (pos < s.length && (s[pos] == '+' || s[pos] == '-')) pos++
                while (pos < s.length && s[pos].isDigit()) pos++
            }
            val token = s.substring(start, pos)
            return JsonVal.Num(token.toDouble())
        }
    }

    // Domain JSON conversions
    fun twinToJson(twin: DigitalTwin, pretty: Boolean = true): String = stringify(twinToVal(twin), pretty)

    fun twinToVal(twin: DigitalTwin): JsonVal.Obj = JsonVal.Obj(
        linkedMapOf(
            "name" to JsonVal.Str(twin.name),
            "institution" to JsonVal.Str(twin.institution),
            "degree" to JsonVal.Str(twin.degree),
            "gpa" to JsonVal.Str(twin.gpa),
            "experience_level" to JsonVal.Str(twin.experienceLevel),
            "strengths_summary" to JsonVal.Str(twin.strengthsSummary),
            "core_competencies" to JsonVal.Arr(twin.coreCompetencies.map(JsonVal::Str)),
            "theoretical_foundations" to JsonVal.Arr(twin.theoreticalFoundations.map(JsonVal::Str)),
            "coursework" to JsonVal.Arr(twin.coursework.map(JsonVal::Str)),
            "projects" to JsonVal.Arr(
                twin.projects.map { p ->
                    JsonVal.Obj(
                        linkedMapOf(
                            "name" to JsonVal.Str(p.name),
                            "tech" to JsonVal.Str(p.tech),
                            "bullets" to JsonVal.Arr(p.bullets.map(JsonVal::Str)),
                        )
                    )
                }
            ),
        )
    )

    fun valToTwin(obj: JsonVal.Obj): DigitalTwin {
        val projects = obj.arr("projects")?.items?.mapNotNull { item ->
            val pObj = item as? JsonVal.Obj ?: return@mapNotNull null
            ProjectItem(
                name = pObj.str("name") ?: "Academic Project",
                tech = pObj.str("tech") ?: "",
                bullets = pObj.strList("bullets"),
            )
        } ?: emptyList()

        return DigitalTwin(
            name = obj.str("name") ?: "Student Candidate",
            institution = obj.str("institution") ?: "Pakistani Partner University",
            degree = obj.str("degree") ?: "BS Computer Science",
            gpa = obj.str("gpa") ?: "3.40 / 4.00",
            experienceLevel = obj.str("experience_level") ?: "Undergraduate",
            strengthsSummary = obj.str("strengths_summary") ?: "",
            coreCompetencies = obj.strList("core_competencies"),
            theoreticalFoundations = obj.strList("theoretical_foundations"),
            coursework = obj.strList("coursework"),
            projects = projects,
        )
    }

    fun vaultToJson(vault: StudentVaultSnapshot): String {
        val map = LinkedHashMap<String, JsonVal>()
        map["selected_job_id"] = JsonVal.Str(vault.selectedJobId)
        map["extracted_raw_text"] = JsonVal.Str(vault.extractedRawText)
        vault.customJob?.let { cj ->
            map["custom_job"] = JsonVal.Obj(
                linkedMapOf(
                    "id" to JsonVal.Str(cj.id),
                    "title" to JsonVal.Str(cj.title),
                    "company" to JsonVal.Str(cj.company),
                    "city" to JsonVal.Str(cj.city),
                    "city_display" to JsonVal.Str(cj.cityDisplay),
                    "salary_pkr" to JsonVal.Str(cj.salaryPkr),
                    "work_mode" to JsonVal.Str(cj.workMode),
                    "description" to JsonVal.Str(cj.description),
                    "required_skills" to JsonVal.Arr(cj.requiredSkills.map(JsonVal::Str)),
                    "nice_to_have" to JsonVal.Arr(cj.niceToHave.map(JsonVal::Str)),
                )
            )
        }
        vault.digitalTwin?.let { map["digital_twin"] = twinToVal(it) }
        vault.matchResult?.let { m ->
            map["match_result"] = JsonVal.Obj(
                linkedMapOf(
                    "match_score" to JsonVal.Num(m.matchScore.toDouble()),
                    "matched_skills" to JsonVal.Arr(m.matchedSkills.map(JsonVal::Str)),
                    "missing_skills" to JsonVal.Arr(m.missingSkills.map(JsonVal::Str)),
                    "match_verdict" to JsonVal.Str(m.matchVerdict),
                    "gap_analysis" to JsonVal.Str(m.gapAnalysis),
                    "hiring_manager_note" to JsonVal.Str(m.hiringManagerNote),
                )
            )
        }
        vault.baseMatchScoreBeforeSprint?.let { map["base_match_score"] = JsonVal.Num(it.toDouble()) }
        vault.sprintRoadmap?.let { sr ->
            map["sprint_roadmap"] = JsonVal.Obj(
                linkedMapOf(
                    "sprint_title" to JsonVal.Str(sr.sprintTitle),
                    "sprint_objective" to JsonVal.Str(sr.sprintObjective),
                    "daily_plan" to JsonVal.Arr(
                        sr.dailyPlan.map { d ->
                            JsonVal.Obj(
                                linkedMapOf(
                                    "id" to JsonVal.Str(d.id),
                                    "day_tag" to JsonVal.Str(d.dayTag),
                                    "focus_area" to JsonVal.Str(d.focusArea),
                                    "key_skill" to JsonVal.Str(d.keySkill),
                                    "tasks" to JsonVal.Arr(d.tasks.map(JsonVal::Str)),
                                    "deliverable" to JsonVal.Str(d.deliverable),
                                )
                            )
                        }
                    ),
                    "micro_project" to JsonVal.Obj(
                        linkedMapOf(
                            "title" to JsonVal.Str(sr.microProject.title),
                            "business_context" to JsonVal.Str(sr.microProject.businessContext),
                            "architecture_highlights" to JsonVal.Arr(sr.microProject.architectureHighlights.map(JsonVal::Str)),
                            "github_repo_name" to JsonVal.Str(sr.microProject.githubRepoName),
                        )
                    ),
                )
            )
        }
        map["completed_milestone_ids"] = JsonVal.Arr(vault.completedMilestoneIds.map(JsonVal::Str))
        map["sprint_acquired_skills"] = JsonVal.Arr(vault.sprintAcquiredSkills.map(JsonVal::Str))
        vault.tailoredResumeMarkdown?.let { map["tailored_resume"] = JsonVal.Str(it) }
        vault.interviewDrill?.let { drill ->
            map["interview_drill"] = JsonVal.Obj(
                linkedMapOf(
                    "behavioral" to JsonVal.Arr(
                        drill.behavioralQuestions.map { q ->
                            JsonVal.Obj(
                                linkedMapOf(
                                    "question" to JsonVal.Str(q.question),
                                    "competency" to JsonVal.Str(q.competency),
                                    "star_guide" to JsonVal.Str(q.starGuide),
                                )
                            )
                        }
                    ),
                    "technical" to JsonVal.Arr(
                        drill.technicalQuestions.map { q ->
                            JsonVal.Obj(
                                linkedMapOf(
                                    "question" to JsonVal.Str(q.question),
                                    "stack_focus" to JsonVal.Str(q.stackFocus),
                                    "model_answer_highlights" to JsonVal.Str(q.modelAnswerHighlights),
                                )
                            )
                        }
                    ),
                )
            )
        }
        map["practiced_question_keys"] = JsonVal.Arr(vault.practicedQuestionKeys.map(JsonVal::Str))
        return stringify(JsonVal.Obj(map), pretty = false)
    }

    fun jsonToVault(json: String): StudentVaultSnapshot? {
        val obj = parseSafeObject(json) ?: return null
        val customJob = obj.obj("custom_job")?.let { cj ->
            JobOpportunity(
                id = cj.str("id") ?: "custom",
                title = cj.str("title") ?: "Junior Software Engineer (Full-Stack)",
                company = cj.str("company") ?: "PakTech Ventures",
                city = cj.str("city") ?: "Islamabad",
                cityDisplay = cj.str("city_display") ?: "Islamabad / Hybrid",
                salaryPkr = cj.str("salary_pkr") ?: "Market Competitive",
                workMode = cj.str("work_mode") ?: "Hybrid",
                description = cj.str("description") ?: "",
                requiredSkills = cj.strList("required_skills"),
                niceToHave = cj.strList("nice_to_have"),
            )
        }
        val matchResult = obj.obj("match_result")?.let { m ->
            MatchResult(
                matchScore = m.intVal("match_score") ?: 0,
                matchedSkills = m.strList("matched_skills"),
                missingSkills = m.strList("missing_skills"),
                matchVerdict = m.str("match_verdict") ?: "",
                gapAnalysis = m.str("gap_analysis") ?: "",
                hiringManagerNote = m.str("hiring_manager_note") ?: "",
            )
        }
        val sprintRoadmap = obj.obj("sprint_roadmap")?.let { sr ->
            val days = sr.arr("daily_plan")?.items?.mapNotNull { item ->
                val d = item as? JsonVal.Obj ?: return@mapNotNull null
                SprintMilestone(
                    id = d.str("id") ?: return@mapNotNull null,
                    dayTag = d.str("day_tag") ?: "",
                    focusArea = d.str("focus_area") ?: "",
                    keySkill = d.str("key_skill") ?: "",
                    tasks = d.strList("tasks"),
                    deliverable = d.str("deliverable") ?: "",
                )
            } ?: emptyList()
            val mp = sr.obj("micro_project")
            SprintRoadmap(
                sprintTitle = sr.str("sprint_title") ?: "7-Day Micro-Sprint",
                sprintObjective = sr.str("sprint_objective") ?: "",
                dailyPlan = days,
                microProject = MicroProject(
                    title = mp?.str("title") ?: "Capstone Micro-Project",
                    businessContext = mp?.str("business_context") ?: "",
                    architectureHighlights = mp?.strList("architecture_highlights") ?: emptyList(),
                    githubRepoName = mp?.str("github_repo_name") ?: "twincareer-sprint",
                ),
            )
        }
        val interviewDrill = obj.obj("interview_drill")?.let { drill ->
            val beh = drill.arr("behavioral")?.items?.mapNotNull { item ->
                val q = item as? JsonVal.Obj ?: return@mapNotNull null
                BehavioralQuestion(
                    question = q.str("question") ?: return@mapNotNull null,
                    competency = q.str("competency") ?: "",
                    starGuide = q.str("star_guide") ?: "",
                )
            } ?: emptyList()
            val tech = drill.arr("technical")?.items?.mapNotNull { item ->
                val q = item as? JsonVal.Obj ?: return@mapNotNull null
                TechnicalQuestion(
                    question = q.str("question") ?: return@mapNotNull null,
                    stackFocus = q.str("stack_focus") ?: "",
                    modelAnswerHighlights = q.str("model_answer_highlights") ?: "",
                )
            } ?: emptyList()
            if (beh.isNotEmpty() || tech.isNotEmpty()) InterviewDrill(beh, tech) else null
        }

        return StudentVaultSnapshot(
            selectedJobId = obj.str("selected_job_id") ?: "job_2",
            customJob = customJob,
            digitalTwin = obj.obj("digital_twin")?.let(::valToTwin),
            extractedRawText = obj.str("extracted_raw_text") ?: "",
            matchResult = matchResult,
            baseMatchScoreBeforeSprint = obj.intVal("base_match_score"),
            sprintRoadmap = sprintRoadmap,
            completedMilestoneIds = obj.strList("completed_milestone_ids").toSet(),
            sprintAcquiredSkills = obj.strList("sprint_acquired_skills").toSet(),
            tailoredResumeMarkdown = obj.str("tailored_resume"),
            interviewDrill = interviewDrill,
            practicedQuestionKeys = obj.strList("practiced_question_keys").toSet(),
        )
    }
}
