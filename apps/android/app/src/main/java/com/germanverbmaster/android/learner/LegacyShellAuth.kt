package com.germanverbmaster.android.learner

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.germanverbmaster.android.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

/** Existing production sign-in and encrypted session, presented by the original Account screen. */
@Singleton
class LegacyShellAuth @Inject constructor(@ApplicationContext private val context: Context) {
    val isConfigured = BuildConfig.V2_AUTH_PROJECT.isNotBlank() && BuildConfig.V2_AUTH_PUBLISHABLE_KEY.isNotBlank()
    val client by lazy {
        if (isConfigured) createLearnerAuthClient(context, BuildConfig.V2_AUTH_PROJECT, BuildConfig.V2_AUTH_PUBLISHABLE_KEY)
        else null
    }
    private val oauth by lazy { createLearnerAuthClient(context, BuildConfig.V2_AUTH_PROJECT, BuildConfig.V2_AUTH_PUBLISHABLE_KEY, oauthOnly = true) }

    val emailCallbackAvailable = isConfigured && BuildConfig.V2_AUTH_PROJECT == LEARNER_EMAIL_CALLBACK_PROJECT

    suspend fun submitEmail(action: String, email: String, password: String) {
        submitLearnerEmail(checkNotNull(client), BuildConfig.V2_AUTH_PROJECT, action, email, password)
    }

    suspend fun signIn(activity: Context) {
        val client = checkNotNull(client) { "Sign-in is unavailable in this preview." }
        client.auth.awaitInitialization()
        val url = oauth.auth.getOAuthUrl(Google, learnerOAuthRedirect(context.packageName))
        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        check(withTimeoutOrNull(180_000) { client.auth.sessionStatus.first { it is SessionStatus.Authenticated } } != null) { "Sign-in not completed. Please try again." }
    }

    suspend fun handleCallback(intent: Intent) {
        val uri = intent.data ?: return
        if (!isLearnerOAuthCallback(uri, context.packageName)) return
        val client = checkNotNull(client)
        client.auth.awaitInitialization()
        val session = oauth.auth.exchangeCodeForSession(learnerOAuthCode(uri, context.packageName), saveSession = false)
        client.auth.importSession(session)
    }
}
