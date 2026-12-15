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
import com.germanverbmaster.android.learner.PreviewWordOrderRevision
import com.germanverbmaster.android.learner.hasRepeatedWordBank
import com.germanverbmaster.android.learner.nativeAnswerReady
import kotlinx.serialization.json.encodeToJsonElement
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

    private val root = File(System.getProperty("gm.repoRoot"))
    private val bundle by lazy {
        ContractReader.json.decodeFromString<NativeGuestBundle>(root.resolve("content/guest/practice.json").readText())
    }
    private val candidate by lazy {
        ContractReader.json.decodeFromString<PreviewWordOrderRevision>(
            root.resolve("content/candidates/word-order-heute/word-order-heute.json").readText(),
        )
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
    fun traverseThirtyPublishedQuestions() {
        val general = bundle.packs.filter { it.learningContext == "general" }
        val rubrics = (general.flatMap { it.rubrics } + candidate.rubric).associateBy { it.exerciseId to it.exerciseRevision }
        val exercises = general.flatMap { pack -> pack.session.questions.map { candidate.replace(it).exercise } }
            .distinctBy { it.id to it.revision }
        val ordering = exercises.filterIsInstance<ExerciseWordOrder>()
        val cases = ordering + sample(exercises.filterIsInstance<ExerciseChoice>(), 10) +
            sample(exercises.filterIsInstance<ExerciseGapChoice>(), 30 - ordering.size - 10)
        assertEquals(30, cases.size)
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
            val expected = if (exercise == candidate.exercise) rubric.acceptedAnswers.last() else rubric.acceptedAnswers.first()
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
