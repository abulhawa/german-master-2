package com.germanverbmaster.android.foundation

import com.germanverbmaster.android.learner.LEARNER_EMAIL_CALLBACK_PROJECT
import com.germanverbmaster.android.learner.submitLearnerEmail
import com.sun.net.httpserver.HttpServer
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.InetSocketAddress
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LearnerEmailAccountTest {
    @Test
    fun freshEmailAccountRegistersConfirmsSignsInAndSignsOut() = runBlocking {
        val address = "fresh-learner@example.test"
        val password = "fixture-only-${UUID.randomUUID()}"
        val subject = UUID.randomUUID().toString()
        val user = """{"id":"$subject","aud":"authenticated","role":"authenticated","email":"$address","app_metadata":{},"user_metadata":{},"identities":[],"created_at":"2026-01-01T00:00:00Z"}"""
        val accounts = java.util.concurrent.ConcurrentHashMap<String, String>()
        val confirmed = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/auth/v1/") { exchange ->
            val body = exchange.requestBody.bufferedReader().use { it.readText() }
            val fields = JSONObject(body.ifBlank { "{}" })
            val email = fields.optString("email")
            val secret = fields.optString("password")
            val (status, result) = when (exchange.requestURI.path) {
                "/auth/v1/signup" -> {
                    accounts[email] = secret
                    200 to user
                }
                "/auth/v1/token" -> if (email in confirmed && accounts[email] == secret) {
                    200 to """{"access_token":"fixture-token","token_type":"bearer","refresh_token":"fixture-refresh","expires_in":3600,"user":$user}"""
                } else {
                    400 to """{"code":"invalid_credentials","msg":"Invalid login credentials"}"""
                }
                "/auth/v1/logout" -> 200 to "{}"
                else -> 404 to """{"msg":"Unknown local fixture endpoint"}"""
            }
            val bytes = result.toByteArray()
            exchange.responseHeaders.set("Content-Type", "application/json")
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        val client = createSupabaseClient("http://127.0.0.1:${server.address.port}", "local-fixture") {
            install(Auth) {
                sessionManager = mockk(relaxed = true)
                codeVerifierCache = mockk(relaxed = true)
                autoLoadFromStorage = false
                autoSaveToStorage = false
                alwaysAutoRefresh = false
                enableLifecycleCallbacks = false
            }
        }
        try {
            client.auth.awaitInitialization()
            submitLearnerEmail(client, LEARNER_EMAIL_CALLBACK_PROJECT, "register", address, password)
            assertTrue(accounts.containsKey(address))
            assertNull(client.auth.currentSessionOrNull())
            assertTrue(runCatching {
                submitLearnerEmail(client, LEARNER_EMAIL_CALLBACK_PROJECT, "sign-in", address, password)
            }.isFailure)
            confirmed.add(address)
            assertTrue(runCatching {
                submitLearnerEmail(client, LEARNER_EMAIL_CALLBACK_PROJECT, "sign-in", address, "wrong-password")
            }.isFailure)
            submitLearnerEmail(client, LEARNER_EMAIL_CALLBACK_PROJECT, "sign-in", address, password)
            assertEquals(subject, client.auth.currentSessionOrNull()?.user?.id)
            assertEquals(address, client.auth.currentSessionOrNull()?.user?.email)
            client.auth.signOut()
            assertNull(client.auth.currentSessionOrNull())
        } finally {
            client.close()
            server.stop(0)
        }
    }
}
