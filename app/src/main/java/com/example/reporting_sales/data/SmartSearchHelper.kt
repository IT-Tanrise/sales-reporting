package com.example.reporting_sales.data

import kotlin.math.abs
import kotlin.math.min

object SmartSearchHelper {

    private val punctuationRegex = Regex("[^a-z0-9\\s]+")
    private val whitespaceRegex = Regex("\\s+")

    fun filterAndRank(
        items: List<TransactionItem>,
        rawQuery: String
    ): List<TransactionItem> {
        val normalizedQuery = normalize(rawQuery)
        if (normalizedQuery.isBlank()) return items

        val tokens = normalizedQuery.split(" ").filter { it.isNotBlank() }
        if (tokens.isEmpty()) return items

        val compactQuery = normalizedQuery.replace(" ", "")

        return items.mapNotNull { item ->
            val score = scoreMatch(item, normalizedQuery, compactQuery, tokens)
            if (score > 0) item to score else null
        }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    private fun scoreMatch(
        item: TransactionItem,
        normalizedQuery: String,
        compactQuery: String,
        tokens: List<String>
    ): Int {
        val normalizedClient = normalize(item.clientName)
        val compactClient = normalizedClient.replace(" ", "")
        val normalizedProject = normalize(item.projectName)

        val searchableFields = listOf(
            item.clientName,
            item.projectName,
            item.unitNo,
            item.unitType,
            item.salesName,
            item.salesType,
            item.paymentMethod,
            item.status.label,
            item.statusLabel,
            item.monthFull,
            item.monthShort,
            item.signDate,
            item.rentStartDate,
            item.rentEndDate,
            item.excelNo.toString()
        )

        val normalizedJoined = searchableFields.joinToString(" ") { normalize(it) }
        val compactJoined = normalizedJoined.replace(" ", "")
        val words = normalizedJoined.split(" ").filter { it.isNotBlank() }.distinct()

        var totalScore = 0
        for (token in tokens) {
            val tokenMatchScore = when {
                normalizedClient.contains(token) -> 120
                compactClient.contains(token) -> 100
                normalizedProject.contains(token) -> 80
                normalizedJoined.contains(token) -> 60
                compactJoined.contains(token) -> 50
                token.length >= 4 && matchesFuzzyWord(token, words) -> 25
                else -> 0
            }
            if (tokenMatchScore == 0) return 0
            totalScore += tokenMatchScore
        }

        if (normalizedClient.contains(normalizedQuery) || compactClient.contains(compactQuery)) {
            totalScore += 200
        }
        if (normalizedClient.startsWith(normalizedQuery)) {
            totalScore += 100
        }

        return totalScore
    }

    private fun matchesFuzzyWord(token: String, words: List<String>): Boolean {
        val maxDistance = if (token.length >= 7) 2 else 1
        return words.any { word ->
            if (abs(word.length - token.length) > maxDistance) {
                false
            } else {
                levenshtein(token, word) <= maxDistance
            }
        }
    }

    internal fun normalize(text: String): String {
        return text
            .lowercase()
            .replace(punctuationRegex, " ")
            .replace(whitespaceRegex, " ")
            .trim()
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)

        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }
}
