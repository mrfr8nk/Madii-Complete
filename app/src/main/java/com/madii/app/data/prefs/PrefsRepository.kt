package com.madii.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.madii.app.domain.AppPrefs
import com.madii.app.domain.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.store: DataStore<Preferences> by preferencesDataStore("madii_prefs")

@Singleton
class PrefsRepository @Inject constructor(@ApplicationContext private val context: Context) {
    private object K {
        val theme = stringPreferencesKey("theme")
        val likes = booleanPreferencesKey("n_likes")
        val comments = booleanPreferencesKey("n_comments")
        val follows = booleanPreferencesKey("n_follows")
        val messages = booleanPreferencesKey("n_messages")
    }

    val prefs: Flow<AppPrefs> = context.store.data.map { p ->
        AppPrefs(
            theme = runCatching { ThemeMode.valueOf(p[K.theme] ?: "") }.getOrDefault(ThemeMode.Dark),
            notifyLikes = p[K.likes] ?: true,
            notifyComments = p[K.comments] ?: true,
            notifyFollows = p[K.follows] ?: true,
            notifyMessages = p[K.messages] ?: true,
        )
    }

    suspend fun setTheme(mode: ThemeMode) = context.store.edit { it[K.theme] = mode.name }
    suspend fun setNotifyLikes(on: Boolean) = context.store.edit { it[K.likes] = on }
    suspend fun setNotifyComments(on: Boolean) = context.store.edit { it[K.comments] = on }
    suspend fun setNotifyFollows(on: Boolean) = context.store.edit { it[K.follows] = on }
    suspend fun setNotifyMessages(on: Boolean) = context.store.edit { it[K.messages] = on }
}
