package com.germanverbmaster.android.foundation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.germanverbmaster.android.foundation.contract.*
import com.germanverbmaster.android.learner.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ContinuousPracticeUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun guestDraftSurvivesStoreRecreationWithoutAuthorizingAccountTransfer() {
        val session = ContractReader.session(requireNotNull(javaClass.classLoader?.getResource("practice-formats-session.json")).readText())
        val exercise = session.questions.first().exercise as ExerciseChoice
        val path = java.io.File.createTempFile("continuous-guest", ".json").also { it.delete() }
        try {
            val draft = NativeGuestState(started = true, session = session, draft = AnswerChoice(exercise.options.first().id))
            NativeGuestStore(path).write(draft)
            assertEquals(draft, NativeGuestStore(path).read())
            assertFalse(NativeGuestStore(path).read().saveRequested)
        } finally { NativeGuestStore(path).discard() }
    }

    @Test fun backPreservesDraftWithoutEndingOrDiscardingPractice() {
        val session = ContractReader.session(requireNotNull(javaClass.classLoader?.getResource("practice-formats-session.json")).readText())
        val exercise = session.questions.first().exercise as ExerciseChoice
        val practice = NativePractice(foundationSessionRequest(), session = session, draft = AnswerChoice(exercise.options.first().id))
        val store = object : LearnerStore {
            var cache = LearnerCache(practice = practice)
            override fun read() = cache
            override fun write(value: LearnerCache) { cache = value }
        }
        val repository = LearnerRepository(io.mockk.mockk<LearnerApi>(), store)
        var closed = false
        compose.setContent { FoundationTheme { Column {
            NativePracticeView(practice, false, false, { error("Leaving must not submit or complete work") }, repository,
                { it() }, {}, {}) { closed = true }
        } } }
        compose.onNodeWithText("Question 1").assertDoesNotExist()
        compose.onNodeWithText("End this session?").assertDoesNotExist()
        compose.onNodeWithText("Saved practice options").assertDoesNotExist()
        compose.onNodeWithText("Back", substring = false).performClick()
        assertTrue(closed)
        assertEquals(practice, LearnerRepository(io.mockk.mockk<LearnerApi>(), store).state.practice)
        assertNull(repository.state.practice!!.completion)
    }
}
