package com.twincareer.app.data

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.Inflater

/**
 * Pure-Kotlin PDF & Plain-Text Document Extractor for Android and JVM.
 * Supports real FlateDecode compressed streams (via java.util.zip.Inflater),
 * uncompressed content streams, BT..ET text blocks, Tj/TJ/'/" operators,
 * literal string escapes, octal codes, and UTF-16BE / ASCII hex strings.
 */
object PdfTextExtractor {
    private const val MAX_BYTES = 10 * 1024 * 1024 // 10 MB

    fun extractFromBytes(bytes: ByteArray, fileName: String = "document.pdf"): PdfExtractionResult {
        if (bytes.isEmpty()) {
            return PdfExtractionResult(
                ok = false,
                text = "",
                pageCount = 0,
                warning = "The selected file \"$fileName\" is empty (0 bytes).",
            )
        }
        if (bytes.size > MAX_BYTES) {
            return PdfExtractionResult(
                ok = false,
                text = "",
                pageCount = 0,
                warning = "The selected file exceeds the 10 MB limit.",
            )
        }

        val lowerName = fileName.lowercase()
        if (lowerName.endsWith(".txt")) {
            val txt = String(bytes, StandardCharsets.UTF_8).trim()
            return if (txt.isEmpty()) {
                PdfExtractionResult(false, "", 1, "The text file contains no readable text.")
            } else {
                PdfExtractionResult(true, txt, 1)
            }
        }

        val headerStr = String(bytes, 0, minOf(1024, bytes.size), StandardCharsets.ISO_8859_1)
        if (!headerStr.contains("%PDF-")) {
            return PdfExtractionResult(
                ok = false,
                text = "",
                pageCount = 0,
                warning = "File does not have a valid %PDF- header. Please select a valid PDF or .txt transcript.",
            )
        }

        val rawPdf = String(bytes, StandardCharsets.ISO_8859_1)
        val pageCount = Regex("/Type\\s*/Page\\b(?!s)").findAll(rawPdf).count().coerceAtLeast(1)

        val chunks = mutableListOf<String>()
        val streamRegex = Regex("stream\\r?\\n")
        var searchPos = 0

        while (searchPos < rawPdf.length) {
            val match = streamRegex.find(rawPdf, searchPos) ?: break
            val streamStart = match.range.last + 1
            val endIdx = rawPdf.indexOf("endstream", streamStart)
            if (endIdx < 0) break

            val dictSlice = rawPdf.substring(maxOf(0, match.range.first - 600), match.range.first)
            val isImage = Regex("/Subtype\\s*/Image\\b").containsMatchIn(dictSlice)
            val isFlate = Regex("/Filter\\s*(\\[\\s*)?/FlateDecode\\b").containsMatchIn(dictSlice)

            if (!isImage) {
                var streamEnd = endIdx
                while (streamEnd > streamStart && (bytes[streamEnd - 1] == 10.toByte() || bytes[streamEnd - 1] == 13.toByte())) {
                    streamEnd--
                }
                val slice = bytes.copyOfRange(streamStart, streamEnd)
                val decoded = if (isFlate) {
                    inflate(slice)?.let { String(it, StandardCharsets.ISO_8859_1) } ?: ""
                } else {
                    String(slice, StandardCharsets.ISO_8859_1)
                }

                if (decoded.contains("BT") && decoded.contains("ET")) {
                    val extracted = extractTextFromContentStream(decoded).trim()
                    if (extracted.isNotEmpty()) chunks.add(extracted)
                }
            }
            searchPos = endIdx + 9
        }

        if (chunks.isEmpty() && rawPdf.contains("BT") && rawPdf.contains("ET")) {
            val direct = extractTextFromContentStream(rawPdf).trim()
            if (direct.isNotEmpty()) chunks.add(direct)
        }

        val combined = chunks.joinToString("\n\n")
            .replace("\u0000", "")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()

        if (combined.length < 15) {
            return PdfExtractionResult(
                ok = false,
                text = "",
                pageCount = pageCount,
                warning = "No selectable text found in this PDF (it may be a scanned image). Try pasting transcript text or using the Demo Student Profile.",
            )
        }

        return PdfExtractionResult(ok = true, text = combined, pageCount = pageCount)
    }

    private fun inflate(compressed: ByteArray): ByteArray? {
        for (nowrap in listOf(false, true)) {
            val inflater = Inflater(nowrap)
            try {
                inflater.setInput(compressed)
                val out = ByteArrayOutputStream()
                val buf = ByteArray(4096)
                while (!inflater.finished()) {
                    val count = inflater.inflate(buf)
                    if (count == 0) {
                        if (inflater.needsInput() || inflater.needsDictionary()) break
                    } else {
                        out.write(buf, 0, count)
                    }
                }
                if (out.size() > 0) return out.toByteArray()
            } catch (_: Exception) {
                // Retry with alternate header mode
            } finally {
                inflater.end()
            }
        }
        return null
    }

    private fun decodeLiteralString(raw: String): String {
        val sb = StringBuilder(raw.length)
        var i = 0
        while (i < raw.length) {
            val ch = raw[i]
            if (ch != '\\') {
                sb.append(ch)
                i++
                continue
            }
            if (i + 1 >= raw.length) break
            i++
            when (val next = raw[i]) {
                'n' -> sb.append('\n')
                'r' -> sb.append('\r')
                't' -> sb.append('\t')
                'b' -> sb.append('\b')
                'f' -> sb.append('\u000C')
                '(', ')', '\\' -> sb.append(next)
                '\r' -> if (i + 1 < raw.length && raw[i + 1] == '\n') i++
                '\n' -> {}
                in '0'..'7' -> {
                    var oct = next.toString()
                    if (i + 1 < raw.length && raw[i + 1] in '0'..'7') oct += raw[++i]
                    if (i + 1 < raw.length && raw[i + 1] in '0'..'7') oct += raw[++i]
                    sb.append(oct.toInt(8).toChar())
                }
                else -> sb.append(next)
            }
            i++
        }
        return sb.toString()
    }

    private fun decodeHexString(hexRaw: String): String {
        val clean = hexRaw.replace(Regex("\\s+"), "")
        if (clean.isEmpty()) return ""
        val padded = if (clean.length % 2 == 1) "${clean}0" else clean
        val bytes = ByteArray(padded.length / 2) { idx ->
            padded.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
        }
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
            val sb = StringBuilder()
            var i = 2
            while (i + 1 < bytes.size) {
                val code = ((bytes[i].toInt() and 0xFF) shl 8) or (bytes[i + 1].toInt() and 0xFF)
                sb.append(code.toChar())
                i += 2
            }
            return sb.toString()
        }
        return buildString {
            for (b in bytes) {
                val u = b.toInt() and 0xFF
                if (u == 9 || u == 10 || u == 13 || (u in 32..126) || u >= 160) {
                    append(u.toChar())
                }
            }
        }
    }

    private fun extractTextFromContentStream(streamStr: String): String {
        val lines = mutableListOf<String>()
        val btRegex = Regex("BT([\\s\\S]*?)ET")

        for (blockMatch in btRegex.findAll(streamStr)) {
            val block = blockMatch.groupValues[1]
            val currentLine = StringBuilder()
            var i = 0

            fun flushLine() {
                val trimmed = currentLine.toString().replace(Regex("\\s+"), " ").trim()
                if (trimmed.isNotEmpty()) lines.add(trimmed)
                currentLine.setLength(0)
            }

            while (i < block.length) {
                val ch = block[i]
                if (ch.isWhitespace()) {
                    i++
                    continue
                }
                if (ch == '%') {
                    while (i < block.length && block[i] != '\n' && block[i] != '\r') i++
                    continue
                }
                if (ch == '(') {
                    var depth = 1
                    val raw = StringBuilder()
                    i++
                    while (i < block.length && depth > 0) {
                        val c = block[i]
                        if (c == '\\' && i + 1 < block.length) {
                            raw.append(c).append(block[i + 1])
                            i += 2
                            continue
                        }
                        if (c == '(') depth++
                        else if (c == ')') {
                            depth--
                            if (depth == 0) {
                                i++
                                break
                            }
                        }
                        raw.append(c)
                        i++
                    }
                    var j = i
                    while (j < block.length && block[j].isWhitespace()) j++
                    if (j + 2 <= block.length && block.substring(j, j + 2) == "Tj") {
                        currentLine.append(decodeLiteralString(raw.toString()))
                        i = j + 2
                    } else if (j < block.length && (block[j] == '\'' || block[j] == '"')) {
                        flushLine()
                        currentLine.append(decodeLiteralString(raw.toString()))
                        i = j + 1
                    }
                    continue
                }
                if (ch == '<' && i + 1 < block.length && block[i + 1] != '<') {
                    val end = block.indexOf('>', i + 1)
                    if (end > i) {
                        val hex = block.substring(i + 1, end)
                        i = end + 1
                        var j = i
                        while (j < block.length && block[j].isWhitespace()) j++
                        if (j + 2 <= block.length && block.substring(j, j + 2) == "Tj") {
                            currentLine.append(decodeHexString(hex))
                            i = j + 2
                        } else if (j < block.length && (block[j] == '\'' || block[j] == '"')) {
                            flushLine()
                            currentLine.append(decodeHexString(hex))
                            i = j + 1
                        }
                        continue
                    }
                }
                if (ch == '[') {
                    i++
                    val arrText = StringBuilder()
                    while (i < block.length && block[i] != ']') {
                        val c = block[i]
                        when {
                            c == '(' -> {
                                var depth = 1
                                val raw = StringBuilder()
                                i++
                                while (i < block.length && depth > 0) {
                                    val sc = block[i]
                                    if (sc == '\\' && i + 1 < block.length) {
                                        raw.append(sc).append(block[i + 1])
                                        i += 2
                                        continue
                                    }
                                    if (sc == '(') depth++
                                    else if (sc == ')') {
                                        depth--
                                        if (depth == 0) {
                                            i++
                                            break
                                        }
                                    }
                                    raw.append(sc)
                                    i++
                                }
                                arrText.append(decodeLiteralString(raw.toString()))
                            }
                            c == '<' && i + 1 < block.length && block[i + 1] != '<' -> {
                                val end = block.indexOf('>', i + 1)
                                if (end > i) {
                                    arrText.append(decodeHexString(block.substring(i + 1, end)))
                                    i = end + 1
                                } else {
                                    i++
                                }
                            }
                            c == '-' || c.isDigit() -> {
                                val numSb = StringBuilder()
                                while (i < block.length && (block[i] == '-' || block[i] == '.' || block[i].isDigit())) {
                                    numSb.append(block[i++])
                                }
                                val kern = numSb.toString().toDoubleOrNull()
                                if (kern != null && kern <= -120.0) arrText.append(' ')
                            }
                            else -> i++
                        }
                    }
                    if (i < block.length && block[i] == ']') i++
                    var j = i
                    while (j < block.length && block[j].isWhitespace()) j++
                    if (j + 2 <= block.length && block.substring(j, j + 2) == "TJ") {
                        currentLine.append(arrText)
                        i = j + 2
                    }
                    continue
                }
                if (ch == 'T' && i + 1 < block.length) {
                    val next = block[i + 1]
                    if (next == '*' || next == 'd' || next == 'D' || next == 'm') {
                        flushLine()
                        i += 2
                        continue
                    }
                }
                i++
            }
            flushLine()
        }
        return lines.joinToString("\n")
    }
}
