package com.germanverbmaster.android.learner

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

internal const val LEARNER_EMAIL_CALLBACK_PROJECT = "sqgjsmiaprsuilcjmaav"

internal suspend fun submitLearnerEmail(
    client: SupabaseClient,
    project: String,
    action: String,
    address: String,
    secret: String,
) {
    require(action == "sign-in" || project == LEARNER_EMAIL_CALLBACK_PROJECT)
    when (action) {
        "sign-in" -> client.auth.signInWith(Email) { email = address; password = secret }
        "register" -> client.auth.signUpWith(Email, redirectUrl = "https://germanmaster.qortxai.com/") {
            email = address
            password = secret
        }
        "reset" -> client.auth.resetPasswordForEmail(address, redirectUrl = "https://germanmaster.qortxai.com/?auth=recovery")
        else -> error("Unknown email account action")
    }
}
