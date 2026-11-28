package com.melisse.smop.domain.logic

import java.text.Normalizer
import java.util.Locale

object FrenchTextSearch {
  private val combiningMarks = "\\p{InCombiningDiacriticalMarks}+".toRegex()

  fun normalize(input: String): String {
    val expanded = input
      .lowercase(Locale.FRANCE)
      .replace("œ", "oe")
      .replace("æ", "ae")
      .replace("’", "'")
    val decomposed = Normalizer.normalize(expanded, Normalizer.Form.NFD)
    return combiningMarks.replace(decomposed, "").trim()
  }

  fun matches(haystack: String, query: String): Boolean {
    val q = normalize(query)
    if (q.isEmpty()) return true
    val h = normalize(haystack)
    val tokens = q.split(' ').filter { it.isNotBlank() }
    return tokens.all { h.contains(it) }
  }
}
