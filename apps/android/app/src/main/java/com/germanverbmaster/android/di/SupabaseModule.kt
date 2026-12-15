package com.germanverbmaster.android.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton
import com.germanverbmaster.android.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Retain the binding for compiled imported legacy classes, but fail closed.
 * German Master 2.0 creates its dedicated Auth client outside this module.
 */
@Module
@InstallIn(SingletonComponent::class)
object SupabaseModule {
    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient {
        check(BuildConfig.BUILD_TYPE == "learnerPreview") { "Legacy Supabase provider is disabled in German Master 2.0" }
        // Imported data repositories are local-only in this preview. This client
        // contains no account credentials; real Account sign-in uses LegacyShellAuth.
        return createSupabaseClient("http://127.0.0.1:1", "disabled-legacy-data") { install(Postgrest) }
    }
}
