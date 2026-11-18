package com.germanverbmaster.android.learner

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import com.germanverbmaster.android.R
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.germanverbmaster.android.foundation.*
import com.germanverbmaster.android.foundation.contract.*
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class NativePractice(
    val request: SessionRequest,
    val deviceId: String = UUID.randomUUID().toString(),
    val session: Session? = null,
    val index: Int = 0,
    val draft: Answer? = null,
    val assisted: Boolean = false,
    val order: List<String> = emptyList(),
    val pending: Attempt? = null,
    val exposure: ExposureEvent? = null,
    val evaluation: Evaluation? = null,
    val rejected: Boolean = false,
    val graded: Int = 0,
    val skipped: Int = 0,
    val correct: Int = 0,
    val focus: PracticeFocus? = null,
    val completion: SessionCompletionRequest? = null,
    val completionReceipt: SessionCompletionReceipt? = null,
    val offlinePack: PreparedPack? = null,
    val outbox: List<NativeOfflineWrite> = emptyList()
) {
    init {
        require(index >= 0 && graded >= 0 && skipped >= 0 && correct in 0..graded)
        require(pending == null || exposure == null)
        require(completion == null || session != null)
        require(outbox.size <= 51 && (offlinePack != null || outbox.isEmpty()))
        if(offlinePack != null) {
            require(offlinePack.sessions.any { it == session })
            val writes = outbox.filter { it.completion == null }
            val ids = writes.map { it.attempt?.sessionQuestionId ?: requireNotNull(it.exposure).sessionQuestionId }
            require(ids.distinct().size == ids.size && writes.size == graded + skipped)
            writes.forEach { event ->
                val questionId = event.attempt?.sessionQuestionId ?: requireNotNull(event.exposure).sessionQuestionId
                val question = requireNotNull(session).questions.single { it.id == questionId }
                require((event.attempt?.exerciseRevision ?: event.exposure?.exerciseRevision) == question.exercise.revision)
                require((event.attempt?.deviceId ?: event.exposure?.deviceId) == deviceId)
            }
            require(outbox.filter { it.completion != null }.map { it.completion } == listOfNotNull(completion))
        }
        require(completionReceipt == null || (completion != null && completionReceipt.requestId == completion.requestId && completionReceipt.sessionId == session?.id && completionReceipt.mode == completion.mode))
        require(session != null || (index == 0 && pending == null && exposure == null && evaluation == null))
        session?.let {
            require(index <= it.questions.size && it.questions.size <= request.questionCount)
            require(it.questions.map { q -> q.id }.distinct().size == it.questions.size)
            require(graded + skipped == index + if(evaluation != null) 1 else 0)
            if(pending != null) require(index < it.questions.size && pending.sessionQuestionId == it.questions[index].id && pending.exerciseRevision == it.questions[index].exercise.revision)
            if(exposure != null) require(index < it.questions.size && exposure.sessionQuestionId == it.questions[index].id && exposure.exerciseRevision == it.questions[index].exercise.revision)
        }
    }
    val question get() = requireNotNull(session).questions[index]
    val editable get() = completion == null && pending == null && exposure == null && evaluation == null && !rejected
    fun next(skip: Boolean = false, writes: List<NativeOfflineWrite> = outbox) = copy(index = index + 1, skipped = skipped + if(skip) 1 else 0, draft = null, assisted = false, order = emptyList(), pending = null, exposure = null, evaluation = null, rejected = false, outbox = writes)
}

fun nativeAnswerReady(exercise: Exercise, answer: Answer?): Boolean = when {
    exercise is ExerciseShortAnswer && answer is AnswerShortAnswer -> answer.text.isNotBlank()
    exercise is ExerciseChoice && answer is AnswerChoice -> exercise.options.any { it.id == answer.optionId }
    exercise is ExerciseWordOrder && answer is AnswerWordOrder -> answer.tokenIds.toSet() == exercise.tokens.map { it.id }.toSet() && answer.tokenIds.size == exercise.tokens.size
    exercise is ExerciseCloze && answer is AnswerCloze -> answer.values.map { it.slotId } == exercise.slots.map { it.id } && answer.values.all { it.text.isNotBlank() }
    exercise is ExerciseMultiSlot && answer is AnswerMultiSlot -> answer.values.map { it.slotId } == exercise.slots.map { it.id } && answer.values.all { it.text.isNotBlank() }
    exercise is ExerciseGapChoice && answer is AnswerGapChoice ->
        answer.selections.size == exercise.slots.size && answer.selections.map { it.slotId }.distinct().size == exercise.slots.size &&
        answer.selections.all { v -> exercise.slots.any { s -> s.id == v.slotId && s.options.any { it.id == v.optionId } } }
    exercise is ExerciseMatching && answer is AnswerMatching ->
        answer.pairs.size == exercise.left.size && exercise.left.size == exercise.right.size &&
        answer.pairs.map { it.leftId }.toSet() == exercise.left.map { it.id }.toSet() &&
        answer.pairs.map { it.rightId }.toSet() == exercise.right.map { it.id }.toSet()
    else -> false
}

@Composable
fun NativePracticeView(p: NativePractice, german: Boolean, busy: Boolean, action: (suspend () -> Unit) -> Unit, repository: LearnerRepository, edit: (() -> Unit) -> Unit, openProgress: () -> Unit, openTopics: () -> Unit, close: () -> Unit) {
    fun text(en: String, de: String) = if(german) de else en
    @Composable fun button(label: String, enabled: Boolean = !busy, block: () -> Unit) {
        OutlinedButton(onClick = block, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(label) }
    }
    val c = studyCopy(german)
    BackHandler { close() }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = close) { Text(text("Back", "Zurück")) }
        GrammarReferenceButton(german, compact = true)
        if (p.editable) TextButton(onClick = { action { repository.skip() } }, enabled = !busy) { Text(text("Skip", "Überspringen")) }
    }
    if (p.offlinePack != null) {
        Text(c(R.string.study_saved), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        Text(c(R.string.study_sync_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        p.outbox.forEach { event ->
            val receipt = event.attemptReceipt
            val confirmed = when(receipt) { is AttemptAcknowledgment -> receipt.evaluation; is AttemptDuplicate -> receipt.evaluation; else -> null }
            if (confirmed != null && confirmed.outcome != event.provisional?.outcome) Text(text("Updated result: ", "Aktualisiertes Ergebnis: ") + if(german) confirmed.explanation.de else confirmed.explanation.en)
            if (receipt is AttemptRejection || event.exposureReceipt is ExposureRejected) Text(text("A saved event was not accepted. Further sync has stopped; the event remains saved for review.", "Ein gespeichertes Ereignis wurde nicht akzeptiert. Die Synchronisierung wurde angehalten. Das Ereignis bleibt zur Prüfung gespeichert."))
        }
    }
    val session = p.session
    if(session == null) {
        button(text("Load question", "Aufgabe laden")) { action { repository.startPractice() } }
    } else if(p.index == session.questions.size || p.completion != null) {
        val offlineNextAvailable = p.offlinePack?.sessions?.any { it.id !in repository.state.consumedPreparedSessions } == true
        val transitioning = busy && p.index == session.questions.size && p.completionReceipt == null && (p.offlinePack == null || offlineNextAvailable)
        if (transitioning) {
            Text(text("Continuing practice…", "Übung wird fortgesetzt …"), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        } else {
        Text(text("Continue practising", "Weiter üben"), Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite })
        if (p.index == session.questions.size && (p.offlinePack == null || offlineNextAvailable)) {
            button(text("Next question", "Nächste Aufgabe")) { action { repository.retryBoundaryContinuation() } }
        } else if (p.index < session.questions.size && p.offlinePack == null) {
            button(text("Next question", "Nächste Aufgabe")) { action { repository.finishPractice(); repository.startPractice(p.focus) } }
        } else {
            Text(text("No more questions available offline. Connect to continue, or choose another topic.", "Offline sind keine weiteren Aufgaben verfügbar. Verbinde dich oder wähle ein anderes Thema."))
        }
        button(text("Choose another topic", "Anderes Thema wählen"), block = openTopics)
        }
    } else {
        val exercise = p.question.exercise
        repository.state.catalog?.targets?.find { it.id == exercise.targetId }?.title?.let { title ->
            SuggestionChip(onClick = {}, enabled = false, label = { Text(if (german) title.de else title.en) },
                colors = SuggestionChipDefaults.suggestionChipColors(disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant))
        }
        // Legacy elevated practice card, with the v2 type-driven input renderer.
        // No historical TaskCard or legacy answer submission is reinstated.
        ElevatedCard(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if(german) exercise.instruction.de else exercise.instruction.en, style = MaterialTheme.typography.titleMedium)
                PracticeHeading(exercise.prompt, p.question.id)
                if (exercise is ExerciseChoice || exercise is ExerciseGapChoice || exercise is ExerciseWordOrder || exercise is ExerciseMatching) {
                    LowTypingInput(exercise, p.draft, p.order, german = german, readOnly = !p.editable || busy,
                        onDraft = { value -> edit { repository.draft(value) } }, onOrder = { value -> edit { repository.order(value) } })
                }
            }
        }
        if(p.editable && !busy) {
            fun draft(answer: Answer?) { edit { repository.draft(answer) } }
            fun checkAnswer() {
                val current = repository.state.practice ?: return
                if (current.editable && nativeAnswerReady(current.question.exercise, current.draft)) action { repository.answer() }
            }
            when(exercise) {
                is ExerciseShortAnswer -> AnswerField(text("Answer", "Antwort"), (p.draft as? AnswerShortAnswer)?.text.orEmpty(), onCheck = ::checkAnswer) { draft(AnswerShortAnswer(it)) }
                is ExerciseChoice, is ExerciseWordOrder, is ExerciseGapChoice, is ExerciseMatching -> Unit
                is ExerciseCloze, is ExerciseMultiSlot -> {
                    val slots = if(exercise is ExerciseCloze) exercise.slots else (exercise as ExerciseMultiSlot).slots
                    val values = when(val answer = p.draft) { is AnswerCloze -> answer.values; is AnswerMultiSlot -> answer.values; else -> emptyList() }
                    slots.forEach { slot -> AnswerField(slot.label, values.find { it.slotId == slot.id }?.text.orEmpty(), onCheck = ::checkAnswer) { value ->
                        val next = slots.map { SlotValue(it.id, if(it.id == slot.id) value else values.find { v -> v.slotId == it.id }?.text.orEmpty()) }
                        draft(if(exercise is ExerciseCloze) AnswerCloze(next) else AnswerMultiSlot(next))
                    } }
                }
            }
            TextButton(onClick={ edit { repository.hint() } }, enabled=!p.assisted) { Text(text("Hint", "Hinweis")) }
        } else if (exercise !is ExerciseChoice && exercise !is ExerciseGapChoice && exercise !is ExerciseWordOrder && exercise !is ExerciseMatching) p.draft?.let { Text(foundationAnswerText(it, exercise)) }
        if(p.assisted && p.evaluation == null) Text(if(german) exercise.hint.de else exercise.hint.en)
        if(p.evaluation == null && !p.rejected) {
            if(p.exposure == null) Button(onClick = { action { repository.answer() } }, enabled = !busy && (p.pending != null || nativeAnswerReady(exercise, p.draft)), modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text(text(if(p.pending == null) "Check" else "Retry answer", if(p.pending == null) "Prüfen" else "Antwort erneut senden")) }
            if(p.exposure != null) button(text("Retry skip", "Überspringen erneut senden")) { action { repository.skip() } }
        }
        if(p.pending != null && p.evaluation == null || p.exposure != null) Text(text("Saved on this device; still waiting to sync.", "Auf diesem Gerät gespeichert; noch nicht synchronisiert."))
        p.evaluation?.let { evaluation ->
            val event = p.outbox.find { it.attempt?.sessionQuestionId == p.question.id }
            val confirmed = when (val receipt = event?.attemptReceipt) {
                is AttemptAcknowledgment -> receipt.evaluation
                is AttemptDuplicate -> receipt.evaluation
                else -> null
            }
            val shown = confirmed ?: evaluation
            StudyFeedback(shown.outcome == "correct", p.offlinePack != null && confirmed == null, german,
                p.draft?.let { foundationAnswerText(it, exercise) }, foundationAnswerText(shown.acceptedAnswer, exercise),
                if (german) shown.explanation.de else shown.explanation.en, busy, shown.completedAnswer) { action { repository.continuePractice() } }
        }
        if(p.rejected) Text(text("This answer could not be saved to your progress. Your work is still on this device.", "Diese Antwort konnte nicht in deinem Lernstand gespeichert werden. Deine Übungen bleiben auf diesem Gerät."))
    }
    if (p.session != null && p.index < p.session.questions.size) {
        var reportOpen by remember(p.question.id) { mutableStateOf(false) }
        val savedReport = repository.state.contentReport
        val recorded = repository.state.reportRecorded && savedReport?.sessionQuestionId == p.question.id
        if (recorded) Text(text("Problem reported. Your result is unchanged.", "Das Problem wurde gemeldet. Dein Ergebnis bleibt unverändert."))
        else if (savedReport == null || repository.state.reportRecorded) {
            TextButton(onClick = { reportOpen = true }, enabled = !busy) { Text(text("Report an exercise problem", "Problem mit der Übung melden")) }
            if (reportOpen) {
                listOf("incorrect_answer" to text("Incorrect accepted answer", "Falsche akzeptierte Antwort"), "ambiguous_prompt" to text("Ambiguous prompt", "Mehrdeutige Aufgabenstellung"), "other" to text("Other exercise problem", "Anderes Problem mit der Übung")).forEach { (category, label) ->
                    button(label) { reportOpen = false; action { repository.reportProblem(category) } }
                }
                button(text("Cancel", "Abbrechen")) { reportOpen = false }
            }
        }
    }
    if (p.offlinePack != null) TextButton(onClick = { action { repository.syncSavedWork(); repository.refresh() } }, enabled = !busy && p.outbox.any { !it.delivered }) { Text(text("Sync saved work", "Gespeicherte Arbeit synchronisieren")) }
}
