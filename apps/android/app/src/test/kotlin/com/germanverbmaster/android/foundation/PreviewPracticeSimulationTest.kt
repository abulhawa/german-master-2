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

    @Test
    fun traverseThirtyPublishedQuestions() {
        val source = File(System.getProperty("gm.repoRoot"), "content/guest/practice.json")
        val bundle = ContractReader.json.decodeFromString<NativeGuestBundle>(source.readText())
        val general = bundle.packs.filter { it.learningContext == "general" }
        val rubrics = general.flatMap { it.rubrics }.associateBy { it.exerciseId to it.exerciseRevision }
        val exercises = general.flatMap { it.session.questions.map(Question::exercise) }.distinctBy { it.id to it.revision }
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
            val expected = rubric.acceptedAnswers.first()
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
