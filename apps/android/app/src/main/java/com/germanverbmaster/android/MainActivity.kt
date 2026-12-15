package com.germanverbmaster.android

import android.os.Bundle
import android.content.Intent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.foundation.isSystemInDarkTheme
import com.germanverbmaster.android.domain.model.AppTheme
import com.germanverbmaster.android.domain.model.PracticeMode
import com.germanverbmaster.android.data.repository.PracticeRepository
import com.germanverbmaster.android.navigation.AppNavGraph
import com.germanverbmaster.android.ui.theme.GermanVerbMasterTheme
import com.germanverbmaster.android.ui.theme.ThemeViewModel
import com.germanverbmaster.android.learner.NativeGuestEntry
import java.io.File
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import com.germanverbmaster.android.learner.LegacyShellAuth
import com.germanverbmaster.android.foundation.FoundationTheme
import com.germanverbmaster.android.learner.NativeProviderHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var shellAuth: LegacyShellAuth
    @Inject lateinit var practiceRepository: dagger.Lazy<PracticeRepository>
    private val themeViewModel: ThemeViewModel by viewModels()
    private var authCallback by mutableStateOf<Intent?>(null)
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        authCallback=intent
        handleLegacyCallback(intent)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        authCallback=intent
        enableEdgeToEdge()
        if (BuildConfig.BUILD_TYPE == "learnerPreview") {
            handleLegacyCallback(intent)
            setContent {
                val theme by themeViewModel.themeMode.collectAsState()
                val dark = theme == AppTheme.DARK || theme == AppTheme.SYSTEM && isSystemInDarkTheme()
                GermanVerbMasterTheme(darkTheme = dark) {
                    AppNavGraph(practiceContent = { mode, level ->
                        key(mode, level) {
                            val draftName = if (mode == PracticeMode.ALL && level == null) "gm-legacy-practice"
                                else "gm-legacy-practice-${mode.name}-${level ?: "all"}"
                            NativeGuestEntry(
                                File(noBackupFilesDir, draftName),
                                resources.configuration.locales[0].language == "de",
                                {}, {}, embedded = true, legacyFilter = mode to level,
                                recordPreviewAnswer = practiceRepository.get()::recordPreviewAnswer,
                            )
                        }
                    })
                }
            }
            return
        }
        setContent {
            FoundationTheme {
                NativeProviderHost(
                    BuildConfig.V2_AUTH_PROJECT,
                    BuildConfig.V2_AUTH_PUBLISHABLE_KEY,
                    BuildConfig.V2_API_ORIGIN,
                    noBackupFilesDir,
                    authCallback,
                )
            }
        }
    }

    private fun handleLegacyCallback(intent: Intent) {
        if (BuildConfig.BUILD_TYPE != "learnerPreview" || intent.data == null) return
        lifecycleScope.launch {
            try { shellAuth.handleCallback(intent) }
            catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) {
                android.widget.Toast.makeText(this@MainActivity, "Sign-in not completed. Please try again.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }
}
