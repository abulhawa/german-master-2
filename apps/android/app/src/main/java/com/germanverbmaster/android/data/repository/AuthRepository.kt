package com.germanverbmaster.android.data.repository

import android.content.Context
import android.util.Log
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val shellAuth: com.germanverbmaster.android.learner.LegacyShellAuth
) {
    private val client get() = shellAuth.client
    /** Get the current user ID if logged in */
    val currentUserId: String?
        get() = client?.auth?.currentSessionOrNull()?.user?.id

    val currentUserEmail: String?
        get() = client?.auth?.currentSessionOrNull()?.user?.email

    val sessionStatus = client?.auth?.sessionStatus ?: MutableStateFlow<SessionStatus>(SessionStatus.NotAuthenticated())
    val signInAvailable = shellAuth.isConfigured
    val emailCallbackAvailable = shellAuth.emailCallbackAvailable

    suspend fun submitEmail(action: String, email: String, password: String) =
        shellAuth.submitEmail(action, email, password)

    suspend fun signOut() {
        try {
            client?.auth?.signOut()
        } catch (e: Exception) {
            Log.e("AuthRepository", "Error signing out", e)
        }
    }

    suspend fun signInWithGoogle(context: Context): Result<Unit> = try {
        shellAuth.signIn(context)
        Result.success(Unit)
    } catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
    catch (error: Exception) { Result.failure(error) }
}
