package com.germanverbmaster.android.learner

import androidx.activity.compose.BackHandler
import android.util.AtomicFile
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.germanverbmaster.android.BuildConfig
import com.germanverbmaster.android.foundation.*
import com.germanverbmaster.android.foundation.contract.*
import com.germanverbmaster.android.domain.model.PracticeMode
import com.germanverbmaster.android.data.local.entity.PracticeHistoryEntity
import com.germanverbmaster.android.data.repository.PREVIEW_PRACTICE_TASK_TYPE
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.encodeToJsonElement
import java.io.File
import java.util.UUID
import java.time.Instant

@Serializable
data class GuestStarterContent(val session:Session,val suggestions:Map<String,Map<String,List<String>>>,val rubrics:List<OfflineRubric>)
@Serializable
data class NativeGuestPack(val level:String,val learningContext:String,val topicId:String,val title:LocalizedText,val session:Session,val rubrics:List<OfflineRubric>,val suggestions:Map<String,Map<String,List<String>>>)
@Serializable
data class NativeGuestBundle(val packs:List<NativeGuestPack>)

@Serializable
internal data class PreviewWordOrderHistory(
    val releases: Map<String, String>,
    val rubrics: List<OfflineRubric>,
)

/** A local candidate revision. Existing sessions keep their saved release and revision. */
@Serializable
internal data class PreviewWordOrderRevision(
    val contentReleaseId: String,
    val exercise: Exercise,
    val rubric: OfflineRubric,
) {
    fun replace(question: Question): Question =
        if (question.exercise.id == exercise.id && question.exercise.revision == exercise.revision - 1) {
            question.copy(exercise = exercise)
        } else question
}

internal fun hasRepeatedWordBank(exercise: Exercise): Boolean =
    exercise is ExerciseWordOrder && exercise.prompt.split(" / ") == exercise.tokens.map { it.text }

internal const val WORD_ORDER_INTERVAL = 5

internal fun previewWordOrder(
    questions: List<Pair<Session, Question>>,
    position: Int,
    interval: Int = WORD_ORDER_INTERVAL,
): Pair<Session, Question>? =
    if (questions.isNotEmpty() && position % interval == 0) {
        questions[(position / interval) % questions.size]
    } else null

internal fun previewWordOrderPool(packs: List<NativeGuestPack>): List<Pair<Session, Question>> =
    (0 until (packs.maxOfOrNull { it.session.questions.size } ?: 0)).flatMap { index ->
        packs.mapNotNull { pack -> pack.session.questions.getOrNull(index)?.let { pack.session to it } }
    }

private fun matchesLegacyMode(pack: NativeGuestPack, mode: PracticeMode): Boolean = when (mode) {
    PracticeMode.ALL -> true
    PracticeMode.NOUNS -> pack.topicId in setOf(
        "50000000-0000-4000-8000-000000000600",
        "91000000-0000-4000-8000-000000000600",
        "92000000-0000-4000-8000-000000000600",
    )
    PracticeMode.VERBS -> pack.topicId in setOf(
        "50000000-0000-4000-8000-000000000602",
        "50000000-0000-4000-8000-000000000604",
        "91000000-0000-4000-8000-000000000601",
        "92000000-0000-4000-8000-000000000601",
    )
    PracticeMode.ADJECTIVES -> pack.topicId == "91000000-0000-4000-8000-000000000602"
    PracticeMode.WORD_ORDER -> false
}

/** One saved round is bounded; the eligible published library may be much larger. */
internal fun selectNativeGuestQuestions(eligible:List<Question>,review:List<Question>?=null):List<Question> {
    val keys=eligible.map {it.exercise.id to it.exercise.revision}.toSet()
    val source=review?.takeIf {round -> round.all {(it.exercise.id to it.exercise.revision) in keys}} ?: eligible
    return source.shuffled().take(125).map {it.copy(id=UUID.randomUUID().toString())}
}
@Serializable
data class NativeGuestState(val version:Int=1,val started:Boolean=false,val index:Int=0,val draft:Answer?=null,val order:List<String> = emptyList(),
    val feedback:Evaluation?=null,val graded:Int=0,val correct:Int=0,val assisted:Boolean=false,
    val session:Session?=null,val attempts:List<GuestAttempt> = emptyList(),val deviceId:String=UUID.randomUUID().toString(),
    val saveRequested:Boolean=false,val saveSubject:String?=null,val skippedIndices:List<Int> = emptyList(),val attemptIndices:List<Int> = emptyList(),
    @SerialName("b2PreviewPosition") val wordOrderPreviewPosition: Int = 0)

/** Separate local guest record. Never supplies an identity, account outbox or confirmed mastery. */
class NativeGuestStore(private val path:File) {
    private val pending=AtomicFile(File(path.path+".save"))
    fun read():NativeGuestState {
        val source=if(pending.baseFile.exists())pending else AtomicFile(path)
        val value=try {ContractReader.json.decodeFromString<NativeGuestState>(source.openRead().use {it.readBytes().toString(Charsets.UTF_8)})}
            catch(_:java.io.FileNotFoundException){NativeGuestState()}
        require(value.version==1 && value.index>=0 && value.graded>=0 && value.correct in 0..value.graded)
        return value
    }
    fun write(state:NativeGuestState) {
        val target = if (state.saveRequested) pending else AtomicFile(path)
        val stream = target.startWrite()
        try {
            stream.write(ContractReader.json.encodeToString(state).toByteArray())
            target.finishWrite(stream)
        } catch (error: Exception) {
            target.failWrite(stream)
            throw error
        }
    }
    fun discard(){pending.delete();AtomicFile(path).delete()}
    fun authorize(){write(read().copy(saveRequested=true))}
}

internal fun nativeGuestAnsweredAt(now:Instant=Instant.now()):String = now.truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString()

@Composable
fun NativeGuestEntry(path:File,german:Boolean,language:()->Unit,account:(String)->Unit,continueSaved:(()->Unit)?=null, embedded:Boolean=false,
    legacyFilter: Pair<PracticeMode, String?>? = null,
    recordPreviewAnswer: (suspend (PracticeHistoryEntity) -> Unit)? = null,
) {
    val context=LocalContext.current
    val legacyContent=remember {ContractReader.json.decodeFromString<GuestStarterContent>(context.assets.open("starter.json").bufferedReader().use {it.readText()})}
    val store=remember(path){NativeGuestStore(path)}
    val loaded=remember(store){runCatching {store.read()}}
    val preferences=remember {context.getSharedPreferences("gm-v2-practice-preferences",android.content.Context.MODE_PRIVATE)}
    var level by remember {mutableStateOf(preferences.getString("level","B1")!!)}
    var learningContext by remember {mutableStateOf(if(NativeReleaseCapabilities.workplacePractice)preferences.getString("context","general")!! else "general")}
    var selectedTopic by rememberSaveable {mutableStateOf<String?>(null)}
    var filterLevel by rememberSaveable {mutableStateOf("")}
    var filterType by rememberSaveable {mutableStateOf("")}
    var filterChanged by remember {mutableStateOf(false)}
    val bundle=remember {ContractReader.json.decodeFromString<NativeGuestBundle>(context.assets.open("practice.json").bufferedReader().use{it.readText()})}
    val usePreviewPacks = legacyFilter != null && BuildConfig.BUILD_TYPE == "learnerPreview"
    val previewRevision = remember(usePreviewPacks) {
        if (!usePreviewPacks) null else context.assets.open("word-order-heute.json").bufferedReader().use {
            ContractReader.json.decodeFromString<PreviewWordOrderRevision>(it.readText())
        }
    }
    val previewWordOrderPacks = remember(usePreviewPacks) {
        val expansions = listOf("b1", "b2").flatMap { level -> (1..3).map { "$level-word-order-expansion-$it.json" } }
        val files = listOf("b1-word-order-pilot.json", "b2-word-order-pilot.json") + expansions + "b2-word-order.json"
        if (!usePreviewPacks) emptyList() else files.map { file ->
            context.assets.open(file).bufferedReader().use {
                ContractReader.json.decodeFromString<NativeGuestPack>(it.readText())
            }
        }
    }
    val wordOrderOnly = legacyFilter?.first == PracticeMode.WORD_ORDER
    val oldWordOrder = remember(usePreviewPacks) {
        if (!usePreviewPacks) null else context.assets.open("word-order-expansion-v1.json").bufferedReader().use {
            ContractReader.json.decodeFromString<PreviewWordOrderHistory>(it.readText())
        }
    }
    val wordOrderInterval = if (wordOrderOnly) 1 else WORD_ORDER_INTERVAL
    val wordOrderPool = remember(previewWordOrderPacks, legacyFilter) {
        if (wordOrderOnly && !usePreviewPacks) {
            bundle.packs.filter { pack ->
                pack.learningContext == "general" && (legacyFilter.second == null || legacyFilter.second == pack.level)
            }.flatMap { pack ->
                pack.session.questions.filter { it.exercise is ExerciseWordOrder }.map { pack.session to it }
            }
        } else {
            previewWordOrderPool(previewWordOrderPacks.filter { pack ->
                legacyFilter == (PracticeMode.ALL to pack.level) ||
                    wordOrderOnly && (legacyFilter.second == null || legacyFilter.second == pack.level)
            })
        }
    }
    val packs = bundle.packs.filter { pack ->
        pack.learningContext == learningContext && if (legacyFilter != null) {
            pack.level in setOf("B1", "B2") &&
                (legacyFilter.second == null || pack.level == legacyFilter.second) && matchesLegacyMode(pack, legacyFilter.first)
        } else if (embedded) {
            filterLevel.isEmpty() || pack.level == filterLevel
        } else pack.level == level
    }
    var state by remember(store){mutableStateOf(loaded.getOrDefault(NativeGuestState()))}
    var failed by remember {mutableStateOf(false)}
    var screen by rememberSaveable {mutableStateOf(if(state.saveRequested&&state.started)"practice" else "home")}
    var returnTo by rememberSaveable {mutableStateOf("home")}
    var practiceOrigin by rememberSaveable {mutableStateOf("home")}
    val session = state.session ?: legacyContent.session
    val authoredWordOrderPack = previewWordOrderPacks.firstOrNull { it.session.contentReleaseId == session.contentReleaseId }
    val authoredWordOrderLevel = authoredWordOrderPack?.level ?: oldWordOrder?.releases?.get(session.contentReleaseId)
    val rubrics = if (session.contentReleaseId == legacyContent.session.contentReleaseId) legacyContent.rubrics
        else bundle.packs.flatMap { it.rubrics } + listOfNotNull(previewRevision?.rubric) +
            previewWordOrderPacks.flatMap { it.rubrics } + oldWordOrder?.rubrics.orEmpty()
    val content=GuestStarterContent(session,legacyContent.suggestions + bundle.packs.flatMap {it.suggestions.entries}.associate {it.toPair()},rubrics)
    val scroll=rememberScrollState()
    LaunchedEffect(state.index,state.feedback,screen) {scroll.scrollTo(0)}
    fun text(en:String,de:String)=if(german)de else en
    fun commit(next:NativeGuestState):Boolean = try {store.write(next);state=next;failed=false;true}catch(_:Exception){failed=true;false}
    @Composable fun primary(label:String,enabled:Boolean=true,action:()->Unit) {
        StudyPrimary(label,enabled,action)
    }
    @Composable fun section(content:@Composable ColumnScope.()->Unit) {
        StudyPanel(content)
    }
    val active=state.started && state.index<content.session.questions.size
    val focused=screen=="practice"
    fun exerciseType(exercise: Exercise): String = when (exercise) {
        is ExerciseChoice -> "choice"
        is ExerciseGapChoice -> "gap_choice"
        is ExerciseWordOrder -> "word_order"
        is ExerciseMatching -> "matching"
        else -> ""
    }
    fun start(reviewCurrent:Boolean=false, topic:String?=selectedTopic, advance:Boolean=false) {
        if(loaded.isFailure)return
        practiceOrigin = screen
        if(active && !advance) { screen="practice";return }
        val available=packs.filter {topic==null || it.topicId==topic}
        val eligible = available.flatMap { it.session.questions }
            .map { question -> previewRevision?.replace(question) ?: question }
            .filter { !embedded || exerciseType(it.exercise).let { type -> type.isNotEmpty() && (filterType.isEmpty() || type == filterType) } }
        val previous = content.session.questions.getOrNull(state.index)?.exercise?.id
        val wordOrderChoice = previewWordOrder(wordOrderPool, state.wordOrderPreviewPosition, wordOrderInterval)
        val questions = if (embedded) {
            val alternatives = eligible.filter { it.exercise.id != previous }
            val chosen = wordOrderChoice?.second ?: alternatives.ifEmpty { eligible }.randomOrNull()
            chosen?.let { listOf(it.copy(id=UUID.randomUUID().toString())) }.orEmpty()
        } else selectNativeGuestQuestions(eligible, if(reviewCurrent)state.session?.questions else null)
        if (questions.isNotEmpty()) {
            val baseSession = wordOrderChoice?.first ?: available.first().session
            val release = previewRevision?.takeIf { candidate -> questions.singleOrNull()?.exercise == candidate.exercise }
                ?.contentReleaseId ?: baseSession.contentReleaseId
            val nextSession = baseSession.copy(id = UUID.randomUUID().toString(), questions = questions, contentReleaseId = release)
            val nextPosition = if (wordOrderPool.isEmpty()) 0
                else (state.wordOrderPreviewPosition + 1) % (wordOrderInterval * wordOrderPool.size)
            if (commit(NativeGuestState(started = true, session = nextSession, wordOrderPreviewPosition = nextPosition))) {
                filterChanged = false
                screen = "practice"
            }
        }
    }
    LaunchedEffect(filterLevel, filterType, selectedTopic) {
        if (embedded && (!active || filterChanged && state.draft == null && state.feedback == null)) start(advance = true)
        else if (embedded && screen == "home") start()
    }
    val startLabel=when {
        !state.started -> text("Start practice","Übung starten")
        active -> text("Continue practice","Übung fortsetzen")
        else -> text("Review these questions","Diese Aufgaben wiederholen")
    }
    fun openAccount() {returnTo=screen;screen="account"}
    fun save(mode:String) {try {store.authorize();state=store.read();account(mode)}catch(_:Exception){failed=true}}
    fun backToPractice() {screen=if(active && returnTo=="practice")"practice" else "home"}
    BackHandler(enabled=!embedded && screen!="home") {
        when {
            focused -> screen=practiceOrigin
            screen=="downloads" -> screen="account"
            screen=="account" && returnTo=="practice" && active -> screen="practice"
            else -> screen="home"
        }
    }
    val exercise = if (focused && active) content.session.questions[state.index].exercise else null
    val feedback = state.feedback
    val attempt = state.attempts.lastOrNull()?.takeIf { feedback != null }
    var recorded by remember(attempt?.attemptId) { mutableStateOf(recordPreviewAnswer == null || attempt == null) }
    var historyFailed by remember(attempt?.attemptId) { mutableStateOf(false) }
    var retryHistory by remember(attempt?.attemptId) { mutableIntStateOf(0) }
    if (recordPreviewAnswer != null && exercise != null && feedback != null && attempt != null) {
        LaunchedEffect(attempt.attemptId, retryHistory) {
            historyFailed = false
            try {
                recordPreviewAnswer(PracticeHistoryEntity(
                    taskId = exercise.id,
                    lexemeId = exercise.targetId,
                    lemma = exercise.prompt,
                    pos = "",
                    taskType = PREVIEW_PRACTICE_TASK_TYPE,
                    result = if (feedback.outcome == "correct") "correct" else "incorrect",
                    submittedAnswer = foundationAnswerText(attempt.answer, exercise),
                    correctAnswer = foundationAnswerText(feedback.acceptedAnswer, exercise),
                    responseMs = 0,
                    cefrLevel = authoredWordOrderLevel ?: legacyFilter?.second,
                    hintsUsed = attempt.assistance.isNotEmpty(),
                    submittedAt = attempt.answeredAt,
                    remoteId = attempt.attemptId,
                ))
                recorded = true
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                historyFailed = true
            }
        }
    }
    fun checkAnswer(exercise: Exercise) {
        val answer = requireNotNull(state.draft)
        val rubric = content.rubrics.first { it.exerciseId == exercise.id && it.exerciseRevision == exercise.revision }
        val assistance = if (state.assisted) listOf("hint") else emptyList()
        val evaluation = OfflineGrader.grade(exercise, rubric, ContractReader.json.encodeToJsonElement<Answer>(answer), assistance)
        val submitted = GuestAttempt(UUID.randomUUID().toString(), content.session.contentReleaseId, exercise.id,
            exercise.revision, answer, assistance, nativeGuestAnsweredAt(), state.attempts.size)
        commit(state.copy(feedback = evaluation, graded = state.graded + 1,
            correct = state.correct + if (evaluation.outcome == "correct") 1 else 0,
            attempts = state.attempts + submitted, attemptIndices = state.attemptIndices + state.index))
    }
    fun continuePractice() {
        if (historyFailed) retryHistory++
        else if (recorded) {
            if (embedded) start(advance = true)
            else commit(state.copy(index = state.index + 1, draft = null, order = emptyList(), feedback = null, assisted = false))
        }
    }
    val pinnedActions = legacyFilter != null
    val simpleChoice = pinnedActions && (exercise is ExerciseChoice || exercise is ExerciseGapChoice && exercise.slots.size == 1)
    val scrollScope = rememberCoroutineScope()
    Scaffold(modifier=Modifier.fillMaxSize(),contentWindowInsets=if (pinnedActions) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,containerColor=MaterialTheme.colorScheme.background,
        bottomBar={
            if (!embedded && !focused) LearnerNavigation(screen,german) {returnTo="home";screen=it}
            if (pinnedActions && exercise != null) {
                Surface(tonalElevation = 2.dp) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp)) {
                        if (feedback == null) {
                            if ((exercise is ExerciseChoice || exercise is ExerciseGapChoice) && scroll.canScrollForward) {
                                TextButton(onClick = { scrollScope.launch { scroll.animateScrollBy(scroll.viewportSize * 0.7f) } },
                                    modifier = Modifier.align(androidx.compose.ui.Alignment.End)) {
                                    Text(text("More choices ↓", "Weitere Antworten ↓"))
                                }
                            }
                            primary(text("Check answer", "Antwort prüfen"), nativeAnswerReady(exercise, state.draft)) { checkAnswer(exercise) }
                        } else {
                            if (historyFailed) Text(text("Could not save your answer.", "Die Antwort konnte nicht gespeichert werden."))
                            primary(text("Continue", "Weiter"), recorded || historyFailed, ::continuePractice)
                        }
                    }
                }
            }
        }) {insets->
        Column(Modifier.padding(insets).widthIn(max=720.dp).fillMaxWidth().verticalScroll(scroll)
            .padding(horizontal=if (pinnedActions) 12.dp else 16.dp,vertical=if (pinnedActions) 2.dp else 8.dp),
            verticalArrangement=Arrangement.spacedBy(if (simpleChoice) 4.dp else 8.dp)) {
            if(!embedded && !focused) StudyHeader(german,{openAccount()},showGrammar=screen!="account"&&screen!="downloads")
            if(focused && !embedded) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                TextButton(onClick={screen=practiceOrigin}){Text(text("Close practice","Übung schließen"))}
                TextButton(onClick={openAccount()}){Text(text("Account","Konto"))}
            }
            if (embedded && legacyFilter == null) {
                val all = text("All", "Alle")
                PracticeFilter(text("Level", "Niveau"), filterLevel, listOf("" to all, "B1" to "B1", "B2" to "B2")) {
                    filterLevel = it; filterType = ""; selectedTopic = null; filterChanged = true
                }
                val typeOptions = listOf("choice" to text("Multiple choice", "Auswahl"), "gap_choice" to text("Gap choice", "Lückenauswahl"),
                    "word_order" to text("Word order", "Wortstellung"), "matching" to text("Matching", "Zuordnung"))
                PracticeFilter(text("Question type", "Aufgabentyp"), filterType, listOf("" to all) +
                    typeOptions.filter { (type, _) -> packs.any { pack -> pack.session.questions.any { exerciseType(it.exercise) == type } } }) {
                    filterType = it; selectedTopic = null; filterChanged = true
                }
                val topics = packs.filter { pack -> filterType.isEmpty() || pack.session.questions.any { exerciseType(it.exercise) == filterType } }
                    .distinctBy { it.topicId }.map { it.topicId to if (german) it.title.de else it.title.en }
                PracticeFilter(text("Topics", "Themen"), selectedTopic.orEmpty(), listOf("" to all) + topics) {
                    selectedTopic = it.ifEmpty { null }; filterChanged = true
                }
            }
            if (focused && pinnedActions) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    GrammarReferenceButton(german, inHelpMenu = true, showHint = if (exercise != null && feedback == null) {
                        { if (commit(state.copy(assisted = true))) scrollScope.launch { scroll.scrollTo(0) } }
                    } else null)
                    if (exercise != null && feedback == null) {
                        TextButton(onClick = { start(advance = true) }) { Text(text("Skip", "Überspringen")) }
                    }
                }
            }
            if(focused && !pinnedActions) GrammarReferenceButton(german)
            if (focused && active && state.feedback == null && !pinnedActions) {
                    TextButton(onClick={if(embedded) start(advance = true) else commit(state.copy(index=state.index+1,draft=null,order=emptyList(),assisted=false,skippedIndices=state.skippedIndices+state.index))}){Text(text("Skip","Überspringen"))}
            }
            when(screen) {
                "home" -> {
                    if (legacyFilter != null) {
                        Text(text("No questions available for this filter.", "Keine Aufgaben für diesen Filter verfügbar."))
                        return@Column
                    }
                    StudyPageTitle(text("Your German practice","Deine Deutschübungen"))
                    section {
                        StudyEyebrow(level+text(" · "," · ")+if(learningContext=="work")text("German for work","Deutsch im Beruf")else text("General German","Allgemeines Deutsch"))
                        primary(startLabel,loaded.isSuccess){start(state.started)}
                    }
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                        TextButton(onClick={screen="topics"}){Text(text("View topics","Themen ansehen"))}
                    }
                }
                "topics" -> {
                    StudyPageTitle(text("Topics","Themen"))
                    packs.groupBy { it.topicId }.forEach { (id, pages) ->
                        val title = pages.first().title
                        val count = pages.sumOf { it.session.questions.size }
                        StudyTopicRow(if(german) title.de else title.en, text("$count questions", "$count Aufgaben"), {
                            if (!active) selectedTopic = id
                            start(topic = id)
                        }, loaded.isSuccess)
                    }
                }
                "progress","account","downloads" -> {
                    StudyPageTitle(when(screen){"progress"->text("Progress","Fortschritt");"downloads"->text("Downloads","Downloads");else->text("Settings","Einstellungen")})
                    if(screen=="account") {
                        StudyAppearanceSettings(german,language)
                        SettingsGroup(text("Practice preferences","Übungseinstellungen")) {
                        PracticeLevelSetting(level,german,true) { chosen -> level=chosen;selectedTopic=null;preferences.edit().putString("level",level).apply()}
                        if(NativeReleaseCapabilities.workplacePractice) SettingsRow(text("Practice","Übung"),if(learningContext=="work")text("German for work","Deutsch im Beruf")else text("General German","Allgemeines Deutsch")){learningContext=if(learningContext=="general")"work" else "general";selectedTopic=null;preferences.edit().putString("context",learningContext).apply()}
                        }
                        Text(text("Account","Konto"),style=MaterialTheme.typography.titleLarge)
                    }
                    section {
                        if(screen!="account") Text(text("This page requires an account. Sign in or create an account to continue.","Für diese Seite brauchst du ein Konto. Melde dich an oder erstelle ein Konto, um fortzufahren."),Modifier.semantics {liveRegion=LiveRegionMode.Polite})
                        if(screen=="account" && active) SettingsRow(text("Save progress","Fortschritt speichern")) { save("sign-in") }
                        primary(text("Sign in","Anmelden")){account("sign-in")}
                        OutlinedButton(onClick={account("register")},modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)){Text(text("Create account","Konto erstellen"))}
                        TextButton(onClick={backToPractice()}){Text(text("Back to practice","Zurück zur Übung"))}
                        continueSaved?.let {LearnerButton(text("Continue saved account","Gespeichertes Konto fortsetzen"),true,it)}
                        if(screen=="account") AccountDeletionRequest(german)
                    }
                }
                "practice" -> if(state.index>=content.session.questions.size) {
                    section {
                        Text(text("You've practised the available questions","Du hast die verfügbaren Aufgaben geübt"),Modifier.semantics {heading()},style=MaterialTheme.typography.headlineSmall)
                        Text(text("Review this set or choose another topic. Questions are not repeated automatically.","Wiederhole dieses Paket oder wähle ein anderes Thema. Aufgaben werden nicht automatisch wiederholt."),color=MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text("${state.graded} answered · ${content.session.questions.size-state.graded} skipped","${state.graded} beantwortet · ${content.session.questions.size-state.graded} übersprungen"),Modifier.semantics {liveRegion=LiveRegionMode.Polite})
                        Text(text("${state.correct} correct","${state.correct} richtig"))
                        if(!embedded) primary(text("Save progress","Fortschritt speichern")){save("register")}
                        OutlinedButton(onClick={screen="topics"},modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)){Text(text("Choose another topic","Anderes Thema wählen"))}
                        TextButton(onClick={screen="home"}){Text(text("Finish","Abschließen"))}
                    }
                } else if(loaded.isSuccess) {
                val exercise=content.session.questions[state.index].exercise
                val feedback=state.feedback
                val authoredWordOrder = authoredWordOrderLevel != null
                if (!pinnedActions || feedback == null || feedback.completedAnswer == null && exercise !is ExerciseWordOrder) {
                    val hideWordBankPrompt = pinnedActions && hasRepeatedWordBank(exercise)
                    if (authoredWordOrder) {
                        PracticeHeading(if (german) exercise.instruction.de else exercise.instruction.en, exercise.id)
                    } else if (!hideWordBankPrompt) PracticeHeading(exercise.prompt,exercise.id)
                    if(!authoredWordOrder && exercise !is ExerciseShortAnswer && !simpleChoice && (!pinnedActions || feedback == null)) {
                        val authoredInstruction = if (german) exercise.instruction.de else exercise.instruction.en
                        val instruction = if (pinnedActions && exercise is ExerciseWordOrder) {
                            if (previewRevision?.exercise?.id == exercise.id) {
                                authoredInstruction
                            } else if (hideWordBankPrompt) {
                                text("Build the clause. Drag to reorder.", "Bilde den Nebensatz. Ziehe zum Sortieren.")
                            } else text("Tap words to add them. Drag to reorder.", "Wörter antippen und durch Ziehen sortieren.")
                        } else authoredInstruction
                        Text(instruction, if (hideWordBankPrompt) Modifier.semantics { heading() } else Modifier)
                    }
                }
                if(feedback==null) {
                    if (pinnedActions && state.assisted) {
                        Text(if (german) exercise.hint.de else exercise.hint.en, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    }
                    if(exercise is ExerciseChoice || exercise is ExerciseWordOrder || exercise is ExerciseGapChoice || exercise is ExerciseMatching) {
                        LowTypingInput(exercise,state.draft,state.order,german,
                            {commit(state.copy(draft=it))},{commit(state.copy(order=it,draft=if(it.size==(exercise as? ExerciseWordOrder)?.tokens?.size)AnswerWordOrder(it) else null))},
                            compactChoices = pinnedActions)
                    } else {
                        val suggestions=content.suggestions[exercise.id]
                        if(suggestions==null) when(exercise) {
                            is ExerciseShortAnswer -> AnswerField(text("Answer","Antwort"),(state.draft as? AnswerShortAnswer)?.text.orEmpty()) {commit(state.copy(draft=AnswerShortAnswer(it)))}
                            is ExerciseCloze,is ExerciseMultiSlot -> {
                                val slots=if(exercise is ExerciseCloze)exercise.slots else (exercise as ExerciseMultiSlot).slots
                                val values=when(val answer=state.draft){is AnswerCloze->answer.values;is AnswerMultiSlot->answer.values;else->emptyList()}
                                slots.forEach {slot->AnswerField(slot.label,values.find {it.slotId==slot.id}?.text.orEmpty()) {value->
                                    val next=slots.map {field->SlotValue(field.id,if(field.id==slot.id)value else values.find {it.slotId==field.id}?.text.orEmpty())}
                                    commit(state.copy(draft=if(exercise is ExerciseCloze)AnswerCloze(next)else AnswerMultiSlot(next)))
                                }}
                            }
                            else -> error("Unsupported typed exercise")
                        }
                        else suggestions.forEach {(slot,options)->
                            Text(if(slot=="answer")text("Choose an answer","Wähle eine Antwort")else when(exercise) {
                                is ExerciseCloze -> exercise.slots.first {it.id==slot}.label
                                is ExerciseMultiSlot -> exercise.slots.first {it.id==slot}.label
                                else -> slot
                            })
                            options.forEach {option->
                                val selected=when(val answer=state.draft) {
                                    is AnswerShortAnswer -> answer.text==option
                                    is AnswerCloze -> answer.values.any {it.slotId==slot && it.text==option}
                                    is AnswerMultiSlot -> answer.values.any {it.slotId==slot && it.text==option}
                                    else -> false
                                }
                                ChoiceOption(option,selected,choose={
                                    val answer:Answer=when(exercise) {
                                        is ExerciseShortAnswer -> AnswerShortAnswer(option)
                                        is ExerciseCloze -> AnswerCloze(listOf(SlotValue(slot,option)))
                                        is ExerciseMultiSlot -> {
                                            val existing=(state.draft as? AnswerMultiSlot)?.values.orEmpty()
                                            AnswerMultiSlot(exercise.slots.map { field ->
                                                SlotValue(field.id,if(field.id==slot)option else existing.find {it.slotId==field.id}?.text.orEmpty())
                                            })
                                        }
                                        else -> error("Unsupported guest suggestion exercise")
                                    };commit(state.copy(draft=answer))
                                })
                            }
                        }
                    }
                    if (!pinnedActions) {
                        primary(text("Check answer","Antwort prüfen"),nativeAnswerReady(exercise,state.draft)) { checkAnswer(exercise) }
                    }
                    if (!pinnedActions) {
                        TextButton(onClick={commit(state.copy(assisted=true))}){Text(text("Hint","Hinweis"))}
                        if(state.assisted) Text(if(german)exercise.hint.de else exercise.hint.en)
                    }
                } else {
                    val displayedAnswer = if (pinnedActions && exercise is ExerciseWordOrder && feedback.outcome == "correct") {
                        state.draft ?: feedback.acceptedAnswer
                    } else feedback.acceptedAnswer
                    StudyFeedback(feedback.outcome=="correct",true,german,
                        state.draft?.let {foundationAnswerText(it,exercise)},foundationAnswerText(displayedAnswer,exercise),
                        if(german)feedback.explanation.de else feedback.explanation.en,false,feedback.completedAnswer,
                        showContinue = !pinnedActions, compact = pinnedActions, next = ::continuePractice)
                }
                }
            }
            if(loaded.isFailure) Text(text("Saved practice could not be read. It has been preserved.","Gespeicherte Übungen konnten nicht gelesen werden und bleiben erhalten."),Modifier.semantics {liveRegion=LiveRegionMode.Polite})
            if(failed) Text(text("Could not save on this device. Your last saved work is preserved. Try again.","Speichern fehlgeschlagen. Zuletzt gespeicherte Übungen bleiben erhalten. Versuche es erneut."),Modifier.semantics {liveRegion=LiveRegionMode.Polite})
        }
    }
}


@Composable
private fun PracticeFilter(label: String, value: String, choices: List<Pair<String, String>>, select: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        SettingsRow(label, choices.firstOrNull { it.first == value }?.second) { expanded = true }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { (key, name) ->
                DropdownMenuItem(text = { Text(name) }, onClick = { expanded = false; select(key) })
            }
        }
    }
}
