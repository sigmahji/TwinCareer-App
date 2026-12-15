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
}
