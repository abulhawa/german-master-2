package com.germanverbmaster.android.foundation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.germanverbmaster.android.foundation.contract.*
import com.germanverbmaster.android.learner.NativeGuestBundle
import com.germanverbmaster.android.learner.NativeGuestPack
import com.germanverbmaster.android.learner.PreviewWordOrderRevision
import com.germanverbmaster.android.learner.PreviewWordOrderHistory
import com.germanverbmaster.android.learner.hasRepeatedWordBank
import com.germanverbmaster.android.learner.nativeAnswerReady
import com.germanverbmaster.android.learner.WORD_ORDER_INTERVAL
import com.germanverbmaster.android.learner.previewWordOrder
import com.germanverbmaster.android.learner.previewWordOrderPool
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PreviewPracticeSimulationTest {
    @get:Rule val compose = createComposeRule()

    private val root = File(requireNotNull(System.getProperty("gm.repoRoot")))
    private val bundle by lazy {
        ContractReader.json.decodeFromString<NativeGuestBundle>(root.resolve("content/guest/practice.json").readText())
    }
    private val candidate by lazy {
        ContractReader.json.decodeFromString<PreviewWordOrderRevision>(
            root.resolve("content/candidates/word-order-heute/word-order-heute.json").readText(),
        )
    }
    private val b2 by lazy {
        ContractReader.json.decodeFromString<NativeGuestPack>(
            root.resolve("content/candidates/b2-word-order/b2-word-order.json").readText(),
        )
    }
    private val pilotRoot = root.resolve("content/candidates/word-order-pilot")
    private val pilot by lazy {
        listOf("b1", "b2").map { level ->
            ContractReader.json.decodeFromString<NativeGuestPack>(
                pilotRoot.resolve("packs/$level-word-order-pilot.json").readText(),
            )
        }
    }
    private val expansionRoot = root.resolve("content/candidates/word-order-expansion")
    private val expansion by lazy {
        requireNotNull(expansionRoot.resolve("packs").listFiles { file -> file.extension == "json" })
            .sortedBy { it.name }
            .map { ContractReader.json.decodeFromString<NativeGuestPack>(it.readText()) }
    }

    @Test
    fun revisedEmbeddedQuestionAcceptsTimeBeforeTheSubjectWhileSavedRevisionKeepsItsRubric() {
        val historical = ContractReader.json.decodeFromString<PreviewWordOrderHistory>(
            expansionRoot.resolve("history/word-order-expansion-v1.json").readText(),
        )
        assertEquals(540, historical.rubrics.size)
        assertEquals(6, historical.releases.size)
        val id = "b2800000-0000-4000-8000-000000001203"
        val pack = expansion.single { item -> item.session.questions.any { it.exercise.id == id } }
        val question = pack.session.questions.single { it.exercise.id == id }
        val exercise = question.exercise as ExerciseWordOrder
        val reviewed = pack.rubrics.single { it.exerciseId == exercise.id }
        val original = historical.rubrics.single { it.exerciseId == exercise.id }
        val alternative = AnswerWordOrder(listOf("t1", "t2", "t3", "t5", "t4", "t6"))
        val encoded = ContractReader.json.encodeToJsonElement<Answer>(alternative)
        assertEquals("Es bleibt unklar, ob noch heute die Reparatur abgeschlossen werden kann.",
            foundationAnswerText(alternative, exercise))
        assertEquals("correct", OfflineGrader.grade(exercise, reviewed, encoded, emptyList()).outcome)
        assertEquals("incorrect", OfflineGrader.grade(exercise.copy(revision = 1), original, encoded, emptyList()).outcome)
        assertFalse(pack.session.contentReleaseId in historical.releases)
    }

    @Test
    fun sixHundredQuestionsCoverAllFamiliesAndAcceptOnlyCompleteOrders() {
        val index = listOf(pilotRoot, expansionRoot).flatMap { source ->
            ContractReader.json.parseToJsonElement(source.resolve("family-index.json").readText())
                .jsonArray.map { it.jsonObject }
        }
        val packs = pilot + expansion
        val gradedSentences = mutableSetOf<String>()
        assertEquals(600, index.size)
        assertEquals(24, index.groupBy { it.getValue("level").jsonPrimitive.content to it.getValue("family").jsonPrimitive.content }.size)
        assertTrue(index.groupBy { it.getValue("level").jsonPrimitive.content to it.getValue("family").jsonPrimitive.content }
            .values.all { it.size == 25 })
        assertEquals(index.map { it.getValue("exerciseId").jsonPrimitive.content }.toSet(),
            packs.flatMap { it.session.questions.map { question -> question.exercise.id } }.toSet())
        for (level in listOf("B1", "B2")) {
            val pool = previewWordOrderPool(packs.filter { it.level == level })
            assertEquals(300, pool.size)
            assertEquals(pool, pool.indices.map { previewWordOrder(pool, it, interval = 1) })
            assertEquals(pool.first(), previewWordOrder(pool, pool.size, interval = 1))
        }
        for (pack in packs) {
            for (question in pack.session.questions) {
                val exercise = question.exercise as ExerciseWordOrder
                val rubric = pack.rubrics.single { it.exerciseId == exercise.id && it.exerciseRevision == exercise.revision }
                val accepted = rubric.acceptedAnswers.map { it as AnswerWordOrder }
                val canonical = accepted.first()
                assertTrue(exercise.id, gradedSentences.add(foundationAnswerText(canonical, exercise)))
                fun grade(answer: AnswerWordOrder) = OfflineGrader.grade(exercise, rubric,
                    ContractReader.json.encodeToJsonElement<Answer>(answer), emptyList()).outcome
                for (answer in accepted) assertEquals(exercise.id, "correct", grade(answer))
                val firstTwoSwapped = listOf(canonical.tokenIds[1], canonical.tokenIds[0]) + canonical.tokenIds.drop(2)
                assertEquals(exercise.id, "incorrect", grade(AnswerWordOrder(firstTwoSwapped)))
                assertThrows(OfflineGradingFailure::class.java) {
                    grade(AnswerWordOrder(canonical.tokenIds.dropLast(1)))
                }
            }
        }
    }

    @Test
    fun pilotCoversTwentyFourFamiliesAndAllValidOrdersGradeCorrectly() {
        val index = ContractReader.json.parseToJsonElement(pilotRoot.resolve("family-index.json").readText())
            .jsonArray.map { it.jsonObject }
        val sentences = mutableSetOf<String>()
        assertEquals(60, index.size)
        for (level in listOf("B1", "B2")) {
            val pack = pilot.single { it.level == level }
            val indexed = index.filter { it.getValue("level").jsonPrimitive.content == level }
            assertEquals(30, pack.session.questions.size)
            assertEquals(12, indexed.map { it.getValue("family").jsonPrimitive.content }.toSet().size)
            assertEquals(pack.session.questions.map { it.exercise.id }.toSet(), indexed.map { it.getValue("exerciseId").jsonPrimitive.content }.toSet())
            val pool = (pilot + b2).filter { it.level == level }
                .flatMap { source -> source.session.questions.map { source.session to it } }
            val cycle = pool.size * WORD_ORDER_INTERVAL
            assertEquals(pool, (0 until cycle).mapNotNull { previewWordOrder(pool, it) })
            assertEquals(pool.first(), previewWordOrder(pool, cycle))
            assertNull(previewWordOrder(pool, 1))
            assertTrue(pack.rubrics.any { it.acceptedAnswers.size > 1 })
            for (question in pack.session.questions) {
                val exercise = question.exercise as ExerciseWordOrder
                val rubric = pack.rubrics.single { it.exerciseId == exercise.id && it.exerciseRevision == exercise.revision }
                val primary = rubric.acceptedAnswers.first() as AnswerWordOrder
                assertTrue("Duplicate sentence: ${exercise.id}", sentences.add(foundationAnswerText(primary, exercise)))
                assertNotEquals("Unshuffled bank: ${exercise.id}", primary.tokenIds, exercise.tokens.map { it.id })
                for (answer in rubric.acceptedAnswers) {
                    assertEquals(exercise.id, "correct", OfflineGrader.grade(exercise, rubric,
                        ContractReader.json.encodeToJsonElement<Answer>(answer), emptyList()).outcome)
                }
            }
        }
    }

    @Test
    fun revisedClauseAcceptsBothPlacementsWithoutChangingThePublishedRevision() {
        val pack = bundle.packs.first { it.session.questions.any { question -> question.exercise.id == candidate.exercise.id } }
        val original = pack.session.questions.first { it.exercise.id == candidate.exercise.id }
        val originalRubric = pack.rubrics.first { it.exerciseId == candidate.exercise.id && it.exerciseRevision == original.exercise.revision }
        val replacement = candidate.replace(original).exercise
        assertEquals(1, original.exercise.revision)
        assertEquals(2, replacement.revision)
        assertTrue(hasRepeatedWordBank(replacement))
        assertFalse(hasRepeatedWordBank((replacement as ExerciseWordOrder).copy(prompt = "Bilde einen Nebensatz.")))
        val standard = AnswerWordOrder(listOf("1", "3", "2", "4", "0", "5"))
        val alternative = AnswerWordOrder(listOf("1", "3", "4", "0", "2", "5"))
        val verbEarly = AnswerWordOrder(listOf("1", "3", "5", "2", "4", "0"))
        fun grade(exercise: Exercise, rubric: OfflineRubric, answer: Answer): String =
            OfflineGrader.grade(exercise, rubric, ContractReader.json.encodeToJsonElement(answer), emptyList()).outcome

        assertEquals("incorrect", grade(original.exercise, originalRubric, alternative))
        assertEquals("correct", grade(replacement, candidate.rubric, standard))
        assertEquals("correct", grade(replacement, candidate.rubric, alternative))
        assertEquals("incorrect", grade(replacement, candidate.rubric, verbEarly))
    }

    @Test
    fun traverseExistingQuestionsAndTheSixtyQuestionPilot() {
        val general = bundle.packs.filter { it.learningContext == "general" }
        val rubrics = (general.flatMap { it.rubrics } + candidate.rubric + (pilot + b2).flatMap { it.rubrics })
            .associateBy { it.exerciseId to it.exerciseRevision }
        val exercises = general.flatMap { pack -> pack.session.questions.map { candidate.replace(it).exercise } }
            .distinctBy { it.id to it.revision }
        val ordering = exercises.filterIsInstance<ExerciseWordOrder>()
        val cases = ordering + sample(exercises.filterIsInstance<ExerciseChoice>(), 10) +
            sample(exercises.filterIsInstance<ExerciseGapChoice>(), 30 - ordering.size - 10) +
            (pilot + b2).flatMap { it.session.questions.map(Question::exercise) }
        assertEquals(122, cases.size)
        var index by mutableStateOf(0)
        var draft by mutableStateOf<Answer?>(null)
        var order by mutableStateOf<List<String>>(emptyList())
        compose.setContent {
            FoundationTheme {
                key(index) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        LowTypingInput(cases[index], draft, order, compactChoices = true, onDraft = { draft = it },
                            onOrder = {
                                order = it
                                draft = if (it.size == (cases[index] as ExerciseWordOrder).tokens.size) AnswerWordOrder(it) else null
                            })
                    }
                }
            }
        }
        cases.forEachIndexed { number, exercise ->
            compose.runOnIdle { index = number; draft = null; order = emptyList() }
            val rubric = rubrics.getValue(exercise.id to exercise.revision)
            val expected = rubric.acceptedAnswers.last()
            fun grade(answer: Answer) = OfflineGrader.grade(exercise, rubric,
                ContractReader.json.encodeToJsonElement<Answer>(answer), emptyList()).outcome
            when (exercise) {
                is ExerciseWordOrder -> {
                    val target = (expected as AnswerWordOrder).tokenIds
                    val words = exercise.tokens.associate { it.id to it.text }
                    val swapped = listOf(target[1], target[0]) + target.drop(2)
                    swapped.forEach { tap(words.getValue(it)) }
                    compose.runOnIdle { assertEquals("incorrect", grade(requireNotNull(draft))) }
                    val first = compose.onNodeWithContentDescription("1. ${words.getValue(swapped[0])}").performScrollTo()
                    val second = compose.onNodeWithContentDescription("2. ${words.getValue(swapped[1])}").performScrollTo()
                    val start = first.fetchSemanticsNode().boundsInRoot
                    val end = second.fetchSemanticsNode().boundsInRoot
                    first.performTouchInput { swipe(center, end.center - start.topLeft, 550) }
                    compose.runOnIdle { assertEquals(exercise.prompt, target, order) }
                }
                is ExerciseChoice -> {
                    val correct = (expected as AnswerChoice).optionId
                    tap(exercise.options.first { option ->
                        rubric.acceptedAnswers.none { it is AnswerChoice && it.optionId == option.id }
                    }.text)
                    compose.runOnIdle { assertEquals("incorrect", grade(requireNotNull(draft))) }
                    tap(exercise.options.first { it.id == correct }.text)
                }
                is ExerciseGapChoice -> {
                    val selections = (expected as AnswerGapChoice).selections.associateBy { it.slotId }
                    for ((slotIndex, slot) in exercise.slots.withIndex()) {
                        val correct = selections.getValue(slot.id).optionId
                        val label = slot.options.first { it.id == correct }.text
                        val occurrence = exercise.slots.take(slotIndex).sumOf { previous ->
                            previous.options.count { it.text == label }
                        }
                        compose.onAllNodesWithText(label, substring = false)[occurrence].performScrollTo().performClick()
                    }
                }
                else -> error("Unexpected exercise type")
            }
            compose.runOnIdle {
                assertTrue(exercise.prompt, nativeAnswerReady(exercise, draft))
                assertEquals(exercise.prompt, "correct", grade(requireNotNull(draft)))
            }
            println("Simulated ${number + 1}: ${exercise::class.simpleName} | ${exercise.prompt}")
        }
    }

    private fun tap(text: String) {
        compose.onNodeWithText(text).performScrollTo().performClick()
    }

    private fun <T> sample(items: List<T>, count: Int): List<T> =
        List(count) { index -> items[index * items.size / count] }
}
