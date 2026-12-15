package com.germanverbmaster.android.data.local

import android.content.res.AssetManager
import com.germanverbmaster.android.data.local.entity.WordEntity
import org.json.JSONObject

/** Approved vocabulary from the legacy repository, bundled only in learnerPreview. */
internal object PreviewVocabulary {
    private val sources = listOf(
        "adjectives" to "Adj", "adverbs" to "Adv", "conjunctions" to "Konj",
        "nouns" to "N", "particles" to "Part", "prepositions" to "Präp",
        "pronouns" to "Pron", "verbs" to "V",
    )

    fun read(assets: AssetManager): List<WordEntity> = sources.flatMapIndexed { sourceIndex, (file, pos) ->
        assets.open("$file.jsonl").bufferedReader().useLines { lines ->
            lines.mapIndexedNotNull { rowIndex, line ->
                if (line.isBlank()) return@mapIndexedNotNull null
                val row = JSONObject(line)
                val lemma = row.getString("lemma")
                val translation = row.text("english")
                if (!row.optBoolean("approved") || translation.isNullOrBlank()) return@mapIndexedNotNull null
                val noun = row.optJSONObject("noun")
                val verb = row.optJSONObject("verb")
                val adjective = row.optJSONObject("adjective")
                WordEntity(
                    id = -(100_000 * (sourceIndex + 1) + rowIndex),
                    lemma = lemma,
                    pos = pos,
                    english = translation,
                    level = row.text("level"),
                    exampleDe = row.text("example_de"),
                    exampleEn = row.text("example_en"),
                    gender = noun?.text("gender"),
                    plural = noun?.text("plural"),
                    separable = verb?.takeIf { it.has("separable") }?.optBoolean("separable"),
                    aux = verb?.text("aux"),
                    praeteritum = verb?.text("praeteritum"),
                    partizip2 = verb?.text("partizipIi"),
                    perfekt = verb?.text("perfekt"),
                    praesensIch = verb?.text("praesensIch"),
                    praesensEr = verb?.text("praesensEr"),
                    comparative = adjective?.text("comparative"),
                    superlative = adjective?.text("superlative"),
                    collectionsJson = row.optJSONArray("collections")?.toString() ?: "[]",
                )
            }.distinctBy { it.lemma.lowercase() }.toList()
        }
    }

    private fun JSONObject.text(key: String) = if (isNull(key)) null else optString(key)
}
