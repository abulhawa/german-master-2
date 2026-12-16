package com.germanverbmaster.android.learner

import android.util.AtomicFile
import com.germanverbmaster.android.foundation.ContractReader
import com.germanverbmaster.android.foundation.PreparedPackReader
import com.germanverbmaster.android.foundation.OfflineGrader
import com.germanverbmaster.android.foundation.contract.*
import kotlinx.coroutines.async
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.util.UUID

interface LearnerApi {
    suspend fun attachGuest(request:GuestAttachmentRequest):AttemptBatchResponse = error("Saving practice unavailable")
    suspend fun adoptGuestRound(request:GuestRoundAdoptionRequest):GuestRoundAdoptionResponse = error("Saving practice unavailable")
    suspend fun deleteLearner(request: PrivacyDeleteRequest): PrivacyDeleteReceipt = error("Deletion unavailable")
    suspend fun exportLearner(): LearnerExport = error("Export unavailable")
    suspend fun preparePack(request: SessionRequest): PreparedPack = error("Prepared packs unavailable")
    suspend fun complete(sessionId: String, request: SessionCompletionRequest): SessionCompletionReceipt = error("Completion unavailable")
    suspend fun report(request: ContentReportRequest): ContentReportReceipt = error("Reporting unavailable")
    suspend fun session(request: FocusedSessionRequest): Session = error("Focused practice unavailable")
    suspend fun session(request: SessionRequest): Session = error("Practice unavailable")
    suspend fun submit(attempt: Attempt): Acknowledgment = error("Practice unavailable")
    suspend fun expose(event: ExposureEvent): ExposureAcknowledgment = error("Practice unavailable")
    suspend fun profile(): LearnerProfile
    suspend fun save(request: ProfileRequest): LearnerProfile
    suspend fun targets(cursor: String): TargetPage
    suspend fun sync(cursor: String): SyncPage
    suspend fun catalog(): Catalog
}

/** Only an owned sync read can request full snapshot recovery. */
class SyncCursorReset : IllegalStateException("Local sync cursor needs a fresh snapshot")

internal class HttpLearnerApi(
    private val origin: String, private val expectedSubject: String?,
    private val credential: suspend () -> String, private val assertCurrent: () -> Unit,
    private val unauthorized: () -> Unit
) : LearnerApi {
    override suspend fun attachGuest(request:GuestAttachmentRequest):AttemptBatchResponse {
        val raw=ContractReader.json.parseToJsonElement(request("/v2/guest-attempts:attach",ContractReader.json.encodeToString(request)))
        ContractShape.checkAttemptBatchResponse(raw)
        return ContractReader.json.decodeFromJsonElement(AttemptBatchResponse.serializer(),raw).also {response->check(response.acknowledgments.map {it.attemptId}==request.attempts.map {it.attemptId})}
    }
    override suspend fun adoptGuestRound(request:GuestRoundAdoptionRequest):GuestRoundAdoptionResponse {
        val raw=ContractReader.json.parseToJsonElement(request("/v2/guest-rounds:adopt",ContractReader.json.encodeToString(request)))
        ContractShape.checkGuestRoundAdoptionResponse(raw)
        return ContractReader.json.decodeFromJsonElement(GuestRoundAdoptionResponse.serializer(),raw).also {
            check(it.session.id==request.requestId && it.session.contentReleaseId==request.contentReleaseId && it.session.questions.size==request.questions.size)
        }
    }
    override suspend fun deleteLearner(request: PrivacyDeleteRequest): PrivacyDeleteReceipt {
        val raw = ContractReader.json.parseToJsonElement(request("/v2/me", ContractReader.json.encodeToString(request), method = "DELETE"))
        ContractShape.checkPrivacyDeleteReceipt(raw)
        return ContractReader.json.decodeFromJsonElement(PrivacyDeleteReceipt.serializer(),raw).also {
            check(it.requestId == request.requestId && (expectedSubject == null || it.subject.equals(expectedSubject,ignoreCase=true))) { "Deletion receipt mismatch" }
        }
    }
    override suspend fun exportLearner(): LearnerExport {
        val raw = ContractReader.json.parseToJsonElement(request("/v2/me/export"))
        ContractShape.checkLearnerExport(raw)
        return ContractReader.json.decodeFromJsonElement(LearnerExport.serializer(),raw).also {
            check(expectedSubject == null || it.subject.equals(expectedSubject,ignoreCase=true)) { "Export account mismatch" }
        }
    }
    override suspend fun preparePack(request: SessionRequest): PreparedPack = PreparedPackReader.read(request("/v2/packs", ContractReader.json.encodeToString(request))).also { check(it.packId == request.requestId) }
    override suspend fun complete(sessionId: String, request: SessionCompletionRequest): SessionCompletionReceipt {
        val raw = ContractReader.json.parseToJsonElement(request("/v2/sessions/$sessionId/complete", ContractReader.json.encodeToString(request)))
        ContractShape.checkSessionCompletionReceipt(raw)
        return ContractReader.json.decodeFromJsonElement(SessionCompletionReceipt.serializer(), raw).also {
            check(it.sessionId == sessionId && it.requestId == request.requestId && it.mode == request.mode)
        }
    }
    override suspend fun report(request: ContentReportRequest): ContentReportReceipt {
        val raw = ContractReader.json.parseToJsonElement(request("/v2/content-reports", ContractReader.json.encodeToString(request)))
        ContractShape.checkContentReportReceipt(raw)
        return ContractReader.json.decodeFromJsonElement(ContentReportReceipt.serializer(), raw).also { check(it.reportId == request.reportId) }
    }
    override suspend fun session(request: FocusedSessionRequest) = ContractReader.session(request("/v2/sessions", ContractReader.json.encodeToString(request)))
    override suspend fun session(request: SessionRequest) = ContractReader.session(request("/v2/sessions", ContractReader.json.encodeToString(request)))
    override suspend fun submit(attempt: Attempt): Acknowledgment = ContractReader.acknowledgments(request("/v2/attempts:batch", ContractReader.json.encodeToString(AttemptBatch("v2", listOf(attempt))))).acknowledgments.single().also { check(it.attemptId == attempt.attemptId) }
    override suspend fun expose(event: ExposureEvent): ExposureAcknowledgment {
        val raw = ContractReader.json.parseToJsonElement(request("/v2/exposures:batch", ContractReader.json.encodeToString(ExposureBatch("v2", listOf(event)))))
        ContractShape.checkExposureBatchResponse(raw)
        return ContractReader.json.decodeFromJsonElement(ExposureBatchResponse.serializer(), raw).acknowledgments.single().also { check(it.eventId == event.eventId) }
    }
    private suspend fun request(path: String, body: String? = null, resetOnInvalidCursor: Boolean = false, method: String = "POST"): String = withContext(Dispatchers.IO) {
        assertCurrent()
        val token = credential()
        assertCurrent()
        val connection = URI("$origin$path").toURL().openConnection() as HttpURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("Authorization", "Bearer $token")
            expectedSubject?.let { connection.setRequestProperty("X-Learner-Subject", it) }
            connection.setRequestProperty("Cache-Control", "no-store")
            if (body != null) {
                connection.requestMethod = method
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            assertCurrent()
            if(status == 401) { unauthorized(); error("Sign in before syncing") }
            if (resetOnInvalidCursor && status == 400) {
                val error = runCatching {
                    val raw = ContractReader.json.parseToJsonElement(connection.errorStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
                    ContractShape.checkApiError(raw)
                    ContractReader.json.decodeFromJsonElement(ApiError.serializer(), raw)
                }.getOrNull()
                if (error?.code == "invalid_cursor") throw SyncCursorReset()
            }
            check(status == 200) { "Local API request failed ($status)" }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.also { assertCurrent() }
        } finally { connection.disconnect() }
    }
    override suspend fun profile(): LearnerProfile {
        val raw = ContractReader.json.parseToJsonElement(request("/v2/profile"))
        ContractShape.checkLearnerProfile(raw)
        return ContractReader.json.decodeFromJsonElement(LearnerProfile.serializer(), raw)
    }
    override suspend fun save(request: ProfileRequest): LearnerProfile {
        val raw = ContractReader.json.parseToJsonElement(request("/v2/profile", ContractReader.json.encodeToString(request)))
        ContractShape.checkLearnerProfile(raw)
        return ContractReader.json.decodeFromJsonElement(LearnerProfile.serializer(), raw)
    }
    override suspend fun targets(cursor: String): TargetPage {
        val suffix = if (cursor.isEmpty()) "" else "?cursor=${URLEncoder.encode(cursor, "UTF-8")}"
        val raw = ContractReader.json.parseToJsonElement(request("/v2/targets$suffix"))
        ContractShape.checkTargetPage(raw)
        return ContractReader.json.decodeFromJsonElement(TargetPage.serializer(), raw)
    }
    override suspend fun catalog(): Catalog {
        val raw = ContractReader.json.parseToJsonElement(request("/v2/catalog"))
        ContractShape.checkCatalog(raw)
        return ContractReader.json.decodeFromJsonElement(Catalog.serializer(), raw)
    }
    override suspend fun sync(cursor: String): SyncPage {
        val raw = ContractReader.json.parseToJsonElement(request("/v2/sync?cursor=${URLEncoder.encode(cursor, "UTF-8")}", resetOnInvalidCursor = true))
        ContractShape.checkSyncPage(raw)
        return ContractReader.json.decodeFromJsonElement(SyncPage.serializer(), raw)
    }
}

@Serializable
data class LearnerCache(
    val version: Int = 1,
    val subjectId: String? = null,
    val deletion: PrivacyDeleteRequest? = null,
    val deletionReceipt: PrivacyDeleteReceipt? = null,
    val deletionLocalComplete: Boolean = false,
    val identityDeletion: NativeIdentityDeletion? = null,
    val signedOut: Boolean = false,
    val localRemovalPending: Boolean = false,
    val authRevocationPending: Boolean = false,
    val profile: LearnerProfile? = null,
    val pending: ProfileRequest? = null,
    val targets: List<ConfirmedTarget> = emptyList(),
    val generatedAt: String? = null,
    val catalog: Catalog? = null,
    val practice: NativePractice? = null,
    val syncCursor: String? = null,
    val contentReport: ContentReportRequest? = null,
    val reportRecorded: Boolean = false,
    val packRequest: SessionRequest? = null,
    val preparedPack: PreparedPack? = null,
    val consumedPreparedSessions: List<String> = emptyList(),
    val completedOffline: List<NativePractice> = emptyList()
)

interface LearnerStore {
    fun read(): LearnerCache
    fun write(value: LearnerCache)
}

/** Atomic replacement in a new debug fixture namespace. Corrupt files remain untouched. */
class AtomicLearnerStore(file: File) : LearnerStore {
    private val atomic = AtomicFile(file)
    override fun read(): LearnerCache {
        val raw = try { atomic.openRead().bufferedReader(Charsets.UTF_8).use { it.readText() } }
        catch (e: java.io.FileNotFoundException) { if (atomic.baseFile.exists()) throw e; return LearnerCache() }
        return ContractReader.json.decodeFromString<LearnerCache>(raw).also {
            require(it.version == 1)
            it.preparedPack?.let { pack -> PreparedPackReader.read(ContractReader.json.encodeToString(pack)) }
            (it.completedOffline + listOfNotNull(it.practice)).forEach { p -> p.offlinePack?.let { pack ->
                PreparedPackReader.read(ContractReader.json.encodeToString(pack))
                require(pack.sessions.any { session -> session == p.session })
            } }
        }
    }
    override fun write(value: LearnerCache) {
        val bytes = ContractReader.json.encodeToString(value).toByteArray(Charsets.UTF_8)
        val stream = atomic.startWrite()
        try { stream.write(bytes); atomic.finishWrite(stream) }
        catch (e: Exception) { atomic.failWrite(stream); throw e }
    }
}

class LearnerRepository(transport: LearnerApi, private val store: LearnerStore, private val account: LearnerAccount? = null, private val revoke: (suspend () -> Unit)? = null) {
    var identityDeletionEnabled: Boolean = false
        internal set
    var identityDeletionTransport: IdentityDeletionTransport? = null
        internal set
    var clearDeletedIdentity: (suspend () -> Unit)? = null
        internal set
    var forgetDeletedIdentity: (suspend () -> Unit)? = null
        internal set
    var authorizeResume: (suspend () -> Unit)? = null
        internal set
    val authenticatedAccount: Boolean get() = revoke != null
    private val deletionApi = account?.let { BoundLearnerApi(transport, it) } ?: transport
    private val api = ActiveLearnerApi(deletionApi) { check(state.identityDeletion == null && state.deletion == null && !state.signedOut) { "Learner deletion pending or completed, or signed out" } }
    private val mutex = Mutex()
    var state = store.read()
        private set
    private fun commit(next: LearnerCache) { account?.assertCurrent(); check(state.identityDeletion == null && state.deletion == null && !state.signedOut); commitPrivacy(next) }
    private fun commitPrivacy(next: LearnerCache) { store.write(next); state = next }
    init {
        state.identityDeletion?.let {
            check(it.receipt == null || it.receipt.requestId == it.request.requestId)
            check(!it.complete || it.receipt is IdentityDeletionCompleted)
            check(state.deletion == null && !state.signedOut)
        }
        check(!state.deletionLocalComplete || state.deletionReceipt != null)
        check(!state.localRemovalPending || state.signedOut)
        check(state.deletion == null || !state.signedOut)
        check(state.deletionReceipt == null || state.deletion != null && state.deletionReceipt!!.requestId == state.deletion!!.requestId && state.deletionReceipt!!.subject == state.subjectId) { "Deletion receipt ownership mismatch" }
        account?.let {
            val subject = it.identity.subject
            check(state.subjectId == subject || state.subjectId == null && (state == LearnerCache() || subject == FIXTURE_SUBJECT)) {
                "Saved learner data belongs to a different account"
            }
            if (state.subjectId == null) commit(state.copy(subjectId = subject))
        }
    }
    /** The same mutex drains uploads before persisting the irreversible barrier. */
    suspend fun deleteIdentity(proof: IdentityDeletionProof? = null) = mutex.withLock {
        val transport = requireNotNull(identityDeletionTransport)
        val clear = requireNotNull(clearDeletedIdentity)
        val subject = requireNotNull(state.subjectId)
        check(state.deletion == null && !state.signedOut)
        var marker = state.identityDeletion ?: run {
            account?.assertCurrent();requireNotNull(proof)
            val bytes=ByteArray(32).also { java.security.SecureRandom().nextBytes(it) }
            NativeIdentityDeletion(IdentityDeletionRecovery("v2",UUID.randomUUID().toString(),java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes))).also {
                commitPrivacy(state.copy(identityDeletion=it))
            }
        }
        if(marker.complete) { forgetDeletedIdentity?.invoke();return@withLock }
        if(marker.receipt !is IdentityDeletionCompleted) {
            val receipt=if(proof==null)transport.recover(marker.request) else transport.begin(marker.request,proof)
            check(receipt.requestId==marker.request.requestId) { "Identity deletion receipt mismatch" }
            marker=marker.copy(receipt=receipt);commitPrivacy(state.copy(identityDeletion=marker))
        }
        if(marker.receipt is IdentityDeletionCompleted) {
            // Preserve the identity receipt if local provider/cache cleanup fails.
            clear()
            commitPrivacy(LearnerCache(subjectId=subject,identityDeletion=marker.copy(complete=true)))
            forgetDeletedIdentity?.invoke()
        }
    }
    /** Explicit retry only. The mutex drains earlier operations before freezing deletion. */
    suspend fun deleteLearner() = mutex.withLock {
        check(!authenticatedAccount) { "Host account deletion is not enabled" }
        check(!state.signedOut)
        account?.assertCurrent()
        val subject = requireNotNull(state.subjectId) { "Deletion requires a bound learner" }
        val request = state.deletion ?: PrivacyDeleteRequest("v2",UUID.randomUUID().toString(),"delete_owned_data").also {
            commitPrivacy(state.copy(deletion = it))
        }
        val receipt = state.deletionReceipt ?: deletionApi.deleteLearner(request).also {
            account?.assertCurrent()
            check(it.subject == subject && it.requestId == request.requestId) { "Deletion receipt mismatch" }
            commitPrivacy(state.copy(deletionReceipt = it))
        }
        account?.assertCurrent()
        // One atomic replacement removes only this subject's cache; retain a terminal marker.
        if(!state.deletionLocalComplete) commitPrivacy(LearnerCache(subjectId = subject,deletion = request,deletionReceipt = receipt,deletionLocalComplete = true))
    }
    suspend fun signOut(removeLocal: Boolean) = mutex.withLock {
        check(state.identityDeletion == null && state.deletion == null)
        account?.assertCurrent()
        val subject = requireNotNull(state.subjectId) { "Sign-out requires a bound learner" }
        if(!state.signedOut) {
            if(!removeLocal) { syncSavedWorkOwned(); account?.assertCurrent() }
            commitPrivacy(state.copy(signedOut = true,localRemovalPending = removeLocal,authRevocationPending = revoke != null))
        }
        if(state.localRemovalPending) {
            account?.assertCurrent()
            commitPrivacy(LearnerCache(subjectId = subject,signedOut = true,authRevocationPending = state.authRevocationPending))
        }
        if(state.authRevocationPending) {
            requireNotNull(revoke) { "Provider revocation required" }.invoke()
            commitPrivacy(state.copy(authRevocationPending = false))
        }
    }
    suspend fun resumeLocalFixture() = mutex.withLock {
        authorizeResume?.invoke()
        account?.assertCurrent()
        check(state.identityDeletion == null && state.deletion == null && state.signedOut && !state.localRemovalPending && !state.authRevocationPending)
        commitPrivacy(state.copy(signedOut = false))
    }
    suspend fun prepareReserve() = mutex.withLock { prepareReserveOwned() }
    private suspend fun prepareReserveOwned() {
        val request = state.packRequest ?: run {
            check(state.pending == null && state.profile?.setupCompleted == true)
            val available = requireNotNull(state.catalog).targets.sumOf { it.availableQuestionCount }
            check(available > 0)
            val request = com.germanverbmaster.android.foundation.foundationSessionRequest().copy(learningContext=if(NativeReleaseCapabilities.workplacePractice)state.profile?.preferences?.learningContext ?: "general" else "general", questionCount = minOf(5,available))
            commit(state.copy(packRequest = request))
            request
        }
        val response = api.preparePack(request)
        val pack = PreparedPackReader.read(ContractReader.json.encodeToString(response))
        check(pack.packId == request.requestId)
        // Whole validated reserve and acknowledgment together; practice and writes untouched.
        commit(state.copy(preparedPack = pack,packRequest = null, consumedPreparedSessions = emptyList()))
    }
    suspend fun startOffline(now: java.time.Instant = java.time.Instant.now()) = mutex.withLock { startOfflineOwned(now) }
    private fun startOfflineOwned(now: java.time.Instant = java.time.Instant.now()) {
        check(state.practice == null) { "Resume saved practice first" }
        val pack = PreparedPackReader.read(ContractReader.json.encodeToString(requireNotNull(state.preparedPack)))
        check(PreparedPackReader.canStart(pack,now)) { "Prepared reserve expired" }
        val session = pack.sessions.firstOrNull { it.id !in state.consumedPreparedSessions } ?: error("Prepared reserve exhausted")
        val request = com.germanverbmaster.android.foundation.foundationSessionRequest().copy(learningContext=if(NativeReleaseCapabilities.workplacePractice)state.profile?.preferences?.learningContext ?: "general" else "general", questionCount = session.questions.size)
        // Slot consumption and complete pinned practice commit together before any question is shown.
        commit(state.copy(practice = NativePractice(request = request,session = session,offlinePack = pack),
            consumedPreparedSessions = state.consumedPreparedSessions + session.id))
    }
    suspend fun syncOffline(sessionId: String) = mutex.withLock { syncOfflineOwned(sessionId) }
    private suspend fun syncOfflineOwned(sessionId: String) {
        fun current(): NativePractice = state.practice?.takeIf { it.session?.id == sessionId && it.offlinePack != null }
            ?: state.completedOffline.single { it.session?.id == sessionId }
        fun save(p: NativePractice) {
            if (state.practice?.session?.id == sessionId) commit(state.copy(practice = p))
            else commit(state.copy(completedOffline = state.completedOffline.map { if(it.session?.id == sessionId) p else it }))
        }
        PreparedPackReader.read(ContractReader.json.encodeToString(requireNotNull(current().offlinePack)))
        while (true) {
            val p = current()
            val index = p.outbox.indexOfFirst { !it.delivered }
            if (index < 0) break
            val event = p.outbox[index]
            check((event.attemptReceipt as? AttemptRejection)?.error?.retryable != false &&
                (event.exposureReceipt as? ExposureRejected)?.error?.retryable != false) { "Rejected event requires review" }
            val next = when {
                event.attempt != null -> {
                    val receipt = api.submit(event.attempt)
                    check(receipt.attemptId == event.attempt.attemptId)
                    event.copy(attemptReceipt = receipt)
                }
                event.exposure != null -> {
                    val receipt = api.expose(event.exposure)
                    check(receipt.eventId == event.exposure.eventId)
                    event.copy(exposureReceipt = receipt)
                }
                else -> {
                    val request = requireNotNull(event.completion)
                    val receipt = api.complete(sessionId,request)
                    val graded = p.outbox.count { it.attempt != null }; val skipped = p.outbox.count { it.exposure != null }
                    val correct = p.outbox.count { when(val ack = it.attemptReceipt) {
                        is AttemptAcknowledgment -> ack.evaluation.outcome == "correct"
                        is AttemptDuplicate -> ack.evaluation.outcome == "correct"
                        else -> false
                    } }
                    check(receipt.requestId == request.requestId && receipt.sessionId == sessionId && receipt.mode == request.mode)
                    check(receipt.plannedCount == p.session?.questions?.size && receipt.gradedCount == graded && receipt.skippedCount == skipped && receipt.correctCount == correct)
                    event.copy(completionReceipt = receipt)
                }
            }
            val latest = current(); val outbox = latest.outbox.toMutableList(); outbox[index] = next
            save(latest.copy(outbox = outbox,completionReceipt = next.completionReceipt ?: latest.completionReceipt))
            check(next.attemptReceipt !is AttemptRejection && next.exposureReceipt !is ExposureRejected) { "Offline event not accepted" }
        }
    }
    suspend fun reportProblem(category: String) = mutex.withLock {
        val request = if (state.contentReport != null && !state.reportRecorded) requireNotNull(state.contentReport) else {
            val question = requireNotNull(state.practice).question
            ContentReportRequest("v2", UUID.randomUUID().toString(), question.id, question.exercise.revision, category)
        }
        commit(state.copy(contentReport = request, reportRecorded = false))
        val receipt = api.report(request)
        check(receipt.reportId == request.reportId && receipt.status == "recorded")
        commit(state.copy(reportRecorded = true))
    }
    suspend fun startPractice(focus: PracticeFocus? = null) = mutex.withLock { startPracticeOwned(focus) }
    private suspend fun startPracticeOwned(focus: PracticeFocus? = null) {
        // A saved request always wins, including a request awaiting its first response.
        check(focus == null || state.practice == null || state.practice?.completionReceipt != null) { "Resume or discard saved practice first" }
        if (state.practice?.completionReceipt != null) {
            val catalog = state.catalog
            val available = when (focus) {
                null -> catalog?.targets?.sumOf { it.availableQuestionCount } ?: 0
                is TargetFocus -> catalog?.targets?.singleOrNull { it.id == focus.id }?.availableQuestionCount ?: 0
                is TopicFocus -> catalog?.targets?.filter { it.topicId == focus.id }?.sumOf { it.availableQuestionCount } ?: 0
            }
            if (available <= 0) return // Keep the completed summary when the pool is exhausted.
            commit(state.copy(practice = null))
        }
        if(state.practice?.session != null && state.practice?.completionReceipt == null) return
        check(state.pending == null && state.profile?.setupCompleted == true)
        if (state.practice == null) {
            val catalog = requireNotNull(state.catalog) { "Refresh question availability before starting" }
            val available = when (focus) {
                null -> catalog.targets.sumOf { it.availableQuestionCount }
                is TargetFocus -> catalog.targets.singleOrNull { it.id == focus.id }?.availableQuestionCount ?: 0
                is TopicFocus -> if (catalog.topics.any { it.id == focus.id }) catalog.targets.filter { it.topicId == focus.id }.sumOf { it.availableQuestionCount } else 0
            }
            check(available > 0) { "No questions available for these preferences" }
            val count = if (focus is TargetFocus) 1 else minOf(5, available)
            commit(state.copy(practice = NativePractice(request = com.germanverbmaster.android.foundation.foundationSessionRequest().copy(learningContext=if(NativeReleaseCapabilities.workplacePractice)state.profile?.preferences?.learningContext ?: "general" else "general", questionCount = count), focus = focus)))
        }
        val p = requireNotNull(state.practice)
        if (p.session == null) {
            val session = p.focus?.let { api.session(FocusedSessionRequest(p.request.apiVersion, p.request.requestId, p.request.questionCount, p.request.capabilities, it, p.request.learningContext)) } ?: api.session(p.request)
            commit(state.copy(practice = p.copy(session = session)))
        }
    }
    fun draft(answer: Answer?) { val p = requireNotNull(state.practice); check(p.editable); commit(state.copy(practice = p.copy(draft = answer))) }
    fun order(ids: List<String>) { val p = requireNotNull(state.practice); check(p.editable); val exercise = p.question.exercise as ExerciseWordOrder; check(ids.distinct() == ids && ids.all { id -> exercise.tokens.any { it.id == id } }); commit(state.copy(practice = p.copy(order = ids, draft = if(ids.size >= 2) AnswerWordOrder(ids) else null))) }
    fun hint() { val p = requireNotNull(state.practice); check(p.editable); commit(state.copy(practice = p.copy(assisted = true))) }
    suspend fun answer() = mutex.withLock { answerOwned() }
    private suspend fun answerOwned() {
        var p = requireNotNull(state.practice)
        check(p.completion == null && p.exposure == null && p.evaluation == null && !p.rejected)
        if (p.pending == null) {
            check(nativeAnswerReady(p.question.exercise, p.draft))
            commit(state.copy(practice = p.copy(pending = com.germanverbmaster.android.foundation.foundationAttempt(requireNotNull(p.session), p.index, requireNotNull(p.draft), p.assisted, p.deviceId))))
            p = requireNotNull(state.practice)
        }
        if (p.offlinePack != null) {
            val question = p.question
            val rubric = p.offlinePack.rubrics.single { it.exerciseId == question.exercise.id && it.exerciseRevision == question.exercise.revision }
            val evaluation = OfflineGrader.grade(question.exercise,rubric,
                ContractReader.json.encodeToJsonElement(Answer.serializer(), requireNotNull(p.pending).answer),requireNotNull(p.pending).assistance)
            commit(state.copy(practice = p.copy(evaluation = evaluation,graded = p.graded + 1,
                correct = p.correct + if(evaluation.outcome == "correct") 1 else 0,
                outbox = p.outbox + NativeOfflineWrite(attempt = p.pending,provisional = evaluation))))
            return
        }
        val result = api.submit(requireNotNull(p.pending))
        check(result.attemptId == p.pending.attemptId)
        val evaluation = when(result) { is AttemptAcknowledgment -> result.evaluation; is AttemptDuplicate -> result.evaluation; is AttemptRejection -> null }
        commit(state.copy(practice = p.copy(evaluation = evaluation, rejected = evaluation == null,
            graded = p.graded + if(evaluation != null) 1 else 0, correct = p.correct + if(evaluation?.outcome == "correct") 1 else 0)))
    }
    suspend fun skip() = mutex.withLock { skipOwned() }
    private suspend fun skipOwned() {
        var p = requireNotNull(state.practice)
        check(p.completion == null && p.pending == null && p.evaluation == null && !p.rejected)
        if(p.exposure == null) {
            commit(state.copy(practice = p.copy(exposure = ExposureEvent(UUID.randomUUID().toString(), p.question.id, p.question.exercise.revision, p.deviceId, "skip", java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString()))))
            p = requireNotNull(state.practice)
        }
        if (p.offlinePack != null) {
            val next = p.next(true,p.outbox + NativeOfflineWrite(exposure = p.exposure))
            commit(state.copy(practice = next))
            if (next.index == requireNotNull(p.session).questions.size) continueOfflineBoundaryOwned()
            return
        }
        val ack = api.expose(requireNotNull(p.exposure))
        check(ack.eventId == p.exposure.eventId)
        val next = if(ack is ExposureRejected) p.copy(rejected = true) else p.next(true)
        commit(state.copy(practice = next))
        if (ack !is ExposureRejected && next.index == requireNotNull(p.session).questions.size) continueOnlineBoundaryOwned(p.focus)
    }
    suspend fun continuePractice() = mutex.withLock {
        val p = requireNotNull(state.practice)
        check(p.completion == null && p.evaluation != null)
        val lastQuestion = p.session != null && p.index + 1 == p.session.questions.size
        val focus = p.focus
        commit(state.copy(practice = p.next()))
        if (lastQuestion && p.offlinePack == null) {
            // Keep the five-question server boundary authoritative and durable,
            // then immediately request another pinned session. Completion and
            // session creation each retain their frozen request across retries.
            continueOnlineBoundaryOwned(focus)
        } else if (lastQuestion && p.offlinePack != null) {
            continueOfflineBoundaryOwned()
        }
    }
    private suspend fun continueOnlineBoundaryOwned(focus: PracticeFocus?) {
        finishPracticeOwned()
        if (requireNotNull(state.practice).completionReceipt != null) startPracticeOwned(focus)
    }
    private suspend fun continueOfflineBoundaryOwned() {
        finishPracticeOwned()
        val completed = requireNotNull(state.practice)
        val pack = PreparedPackReader.read(ContractReader.json.encodeToString(requireNotNull(completed.offlinePack)))
        val next = pack.sessions.firstOrNull { it.id !in state.consumedPreparedSessions } ?: return
        if (!PreparedPackReader.canStart(pack, java.time.Instant.now())) return
        val request = com.germanverbmaster.android.foundation.foundationSessionRequest().copy(
            learningContext = if(NativeReleaseCapabilities.workplacePractice) state.profile?.preferences?.learningContext ?: "general" else "general",
            questionCount = next.questions.size)
        // Archive the completed provisional batch and consume the next prepared
        // session in one durable replacement. A failed write leaves the current
        // batch and its frozen completion event available for retry.
        commit(state.copy(practice = NativePractice(request = request,session = next,offlinePack = pack),
            completedOffline = state.completedOffline + completed,
            consumedPreparedSessions = state.consumedPreparedSessions + next.id))
    }
    suspend fun retryBoundaryContinuation() = mutex.withLock {
        val p = requireNotNull(state.practice)
        check(p.session != null && p.index == p.session.questions.size)
        if (p.offlinePack != null) continueOfflineBoundaryOwned() else {
            if (p.completionReceipt == null) finishPracticeOwned()
            if (requireNotNull(state.practice).completionReceipt != null) startPracticeOwned(p.focus)
        }
    }
    suspend fun finishPractice() = mutex.withLock { finishPracticeOwned() }
    private suspend fun finishPracticeOwned() {
        var p = requireNotNull(state.practice)
        val session = requireNotNull(p.session)
        check((p.pending == null || p.evaluation != null) && p.exposure == null && !p.rejected)
        if (p.completionReceipt != null) return
        if (p.offlinePack != null) {
            if (p.completion == null) {
                val request = SessionCompletionRequest("v2",UUID.randomUUID().toString(),if(p.graded + p.skipped == session.questions.size) "full" else "partial")
                commit(state.copy(practice = p.copy(completion = request,outbox = p.outbox + NativeOfflineWrite(completion = request))))
            }
            return
        }
        if (p.completion == null) {
            commit(state.copy(practice = p.copy(completion = SessionCompletionRequest("v2", UUID.randomUUID().toString(), if(p.graded + p.skipped == session.questions.size) "full" else "partial"))))
            p = requireNotNull(state.practice)
        }
        val request = requireNotNull(p.completion)
        val receipt = api.complete(session.id, request)
        check(receipt.sessionId == session.id && receipt.requestId == request.requestId && receipt.mode == request.mode)
        check(receipt.plannedCount == session.questions.size && receipt.gradedCount + receipt.skippedCount <= receipt.plannedCount && receipt.correctCount <= receipt.gradedCount)
        check(request.mode != "full" || receipt.gradedCount + receipt.skippedCount == receipt.plannedCount)
        commit(state.copy(practice = p.copy(completionReceipt = receipt)))
    }
    fun discardPractice() {
        val p = state.practice
        if (p?.offlinePack != null) {
            check(p.completion != null) { "End the offline session before returning" }
            commit(state.copy(practice = null,completedOffline = state.completedOffline + p))
        } else { check(p?.let { it.completion == null || it.completionReceipt != null } != false); commit(state.copy(practice = null)) }
    }
    /** Read startup data outside the mutation lock; never overwrite a newer account snapshot. */
    suspend fun refreshOnOpen(): Boolean = kotlinx.coroutines.coroutineScope {
        val before = mutex.withLock { state }
        val profile = async { api.profile() }
        val catalog = async { api.catalog() }
        val progress = async { snapshot() }
        val updatedProfile = profile.await()
        val updatedCatalog = catalog.await()
        val fresh = progress.await()
        mutex.withLock {
            if (state.identityDeletion != null || state.deletion != null || state.signedOut ||
                state.profile != before.profile || state.catalog !== before.catalog ||
                state.targets !== before.targets || state.syncCursor != before.syncCursor) return@withLock false
            commit(state.copy(profile = updatedProfile, catalog = updatedCatalog, targets = fresh.targets,
                generatedAt = fresh.generatedAt, syncCursor = fresh.syncCursor))
            true
        }
    }

    suspend fun refresh() = mutex.withLock {
        val profile = api.profile()
        val catalog = api.catalog()
        if (state.syncCursor != null) pullConfirmed()
        // Refresh time-sensitive due flags, including after successful deltas.
        val fresh = snapshot()
        commit(state.copy(profile = profile, catalog = catalog, targets = fresh.targets,
            generatedAt = fresh.generatedAt, syncCursor = fresh.syncCursor))
    }
    private data class Snapshot(val targets: List<ConfirmedTarget>, val generatedAt: String, val syncCursor: String)
    private suspend fun snapshot(): Snapshot {
        val targets = mutableListOf<ConfirmedTarget>()
        val cursors = mutableSetOf<String>()
        var cursor = ""
        var generatedAt: String? = null
        var watermark: String? = null
        do {
            check(cursors.add(cursor)) { "Repeated snapshot cursor" }
            val page = api.targets(cursor)
            if (generatedAt == null) { generatedAt = page.generatedAt; watermark = page.syncCursor }
            check(page.generatedAt == generatedAt && page.syncCursor == watermark) { "Snapshot changed during pagination" }
            targets.addAll(page.targets)
            cursor = page.nextPageCursor
        } while (cursor.isNotEmpty())
        check(targets.map { it.targetId }.distinct().size == targets.size) { "Duplicate snapshot target" }
        return Snapshot(targets, requireNotNull(generatedAt), requireNotNull(watermark))
    }
    private suspend fun pullConfirmed() {
        val seen = mutableSetOf(requireNotNull(state.syncCursor))
        while (true) {
            val page = try { api.sync(requireNotNull(state.syncCursor)) }
            catch (_: SyncCursorReset) {
                val fresh = snapshot()
                commit(state.copy(targets = fresh.targets, generatedAt = fresh.generatedAt, syncCursor = fresh.syncCursor))
                return
            }
            check(!page.hasMore || seen.add(page.nextCursor)) { "Repeated sync cursor" }
            val targets = state.targets.associateBy { it.targetId }.toMutableMap()
            for (change in page.changes) {
                val prior = targets[change.target.targetId]
                if (prior == null || change.target.lastSequence >= prior.lastSequence) targets[change.target.targetId] = change.target
            }
            // Durable data and cursor together, before requesting another page.
            commit(state.copy(targets = targets.values.toList(), syncCursor = page.nextCursor))
            if (!page.hasMore) return
        }
    }
    suspend fun attachGuestPractice(path:File) = mutex.withLock {
        val guestStore=NativeGuestStore(path);val guest=guestStore.read()
        if(!guest.saveRequested || guest.session==null)return@withLock
        val subject=requireNotNull(account).identity.subject
        check(guest.saveSubject==null || guest.saveSubject==subject){"Practice save belongs to another account"}
        val alreadyInstalled=state.practice?.session?.id==guest.session.id
        check(alreadyInstalled || state.practice==null || state.practice?.completionReceipt!=null) { "Finish or explicitly resolve the saved account round before attaching this practice" }
        if(alreadyInstalled) { guestStore.discard();return@withLock }
        guestStore.write(guest.copy(saveSubject=subject))
        val session=requireNotNull(guest.session)
        check(guest.attemptIndices.size==guest.attempts.size) { "Saved practice positions are incomplete; keep the temporary round and retry recovery" }
        val indexed=guest.attempts.mapIndexed { i,attempt ->
            val index=guest.attemptIndices[i]
            check(index in session.questions.indices && session.questions[index].exercise.id==attempt.exerciseId && session.questions[index].exercise.revision==attempt.exerciseRevision){"Saved practice revision is unavailable"}
            GuestRoundAttempt(index,attempt.attemptId,attempt.answer,attempt.assistance,attempt.answeredAt)
        }
        val req=GuestRoundAdoptionRequest("v2",session.id,guest.deviceId,session.contentReleaseId,
            session.questions.map { GuestRoundQuestion(it.exercise.id,it.exercise.revision) },indexed,guest.skippedIndices,
            guest.index,guest.draft,guest.assisted,guest.order.takeIf { it.isNotEmpty() })
        val response=api.adoptGuestRound(req)
        val learningRequest=com.germanverbmaster.android.foundation.foundationSessionRequest().copy(questionCount=session.questions.size)
        val practice=NativePractice(learningRequest,guest.deviceId,response.session,response.index,response.draft,response.assisted,
            response.order.orEmpty(),evaluation=response.evaluation,graded=response.confirmedCount,skipped=response.skippedCount,
            correct=response.correctCount)
        commit(state.copy(practice=practice))
        guestStore.discard()
    }
    suspend fun save(preferences: ProfilePreferences) = mutex.withLock {
        check(state.pending == null) { "Retry or reload pending preferences first" }
        java.time.ZoneId.of(preferences.timezone)
        val profile = requireNotNull(state.profile)
        commit(state.copy(pending = ProfileRequest("v2", UUID.randomUUID().toString(), profile.revision, preferences)))
        sendPending()
    }
    suspend fun retry() = mutex.withLock { sendPending() }
    /** One explicit, dependency-ordered pass. Each helper commits before the next write.
     * No new answer, completion, session or download is invented during reconciliation. */
    suspend fun exportLearner(syncFirst: Boolean): LearnerExport = mutex.withLock {
        if (syncFirst) syncSavedWorkOwned()
        api.exportLearner()
    }
    suspend fun syncSavedWork() = mutex.withLock { syncSavedWorkOwned() }
    private suspend fun syncSavedWorkOwned() {
        check(state.identityDeletion == null && state.deletion == null && !state.signedOut) { "Learner deletion pending or completed, or signed out" }
        if (state.pending != null) sendPending()
        val online = state.practice?.takeIf { it.offlinePack == null }
        if (online != null) {
            check(!online.rejected) { "Rejected event requires review" }
            if (online.session == null) startPracticeOwned()
            if (online.pending != null && online.evaluation == null) answerOwned()
            if (online.exposure != null) skipOwned()
            check(state.practice?.rejected != true) { "Saved event not accepted" }
            if (online.completion != null && online.completionReceipt == null) finishPracticeOwned()
        }
        // Archive order is durable; active practice comes after archived sessions.
        val offline = state.completedOffline + listOfNotNull(state.practice?.takeIf { it.offlinePack != null })
        offline.forEach { syncOfflineOwned(requireNotNull(it.session).id) }
        val report = state.contentReport
        if (report != null && !state.reportRecorded) {
            val receipt = api.report(report)
            check(receipt.reportId == report.reportId && receipt.status == "recorded")
            commit(state.copy(reportRecorded = true))
        }
        if (state.packRequest != null) prepareReserveOwned()
    }
    private suspend fun sendPending() {
        val request = requireNotNull(state.pending)
        api.save(request)
        // Replay may return an older revision: read latest rather than installing it.
        val latest = api.profile()
        commit(state.copy(profile = latest, pending = null))
    }
    /** Explicit recovery only: obtain current server profile before abandoning pending work. */
    suspend fun reloadProfile() = mutex.withLock {
        val latest = api.profile()
        commit(state.copy(profile = latest, pending = null))
    }
}
