package com.example.wubbalistdubapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.wubbalistdubapp.domain.model.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Экстеншен на Context — конкретный DataStore для профиля
private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "profile_prefs"
)

class ProfileDataStore(private val context: Context) {

    companion object {
        private val KEY_FULL_NAME = stringPreferencesKey("full_name")
        private val KEY_AVATAR_URI = stringPreferencesKey("avatar_uri")
        private val KEY_RESUME_URL = stringPreferencesKey("resume_url")
        private val KEY_FAVORITE_PAIR_TIME = stringPreferencesKey("favorite_pair_time")
    }

    // читаем профиль из DataStore и мапим в domain-модель
    val profileFlow: Flow<Profile> = context.profileDataStore.data.map { prefs ->
        Profile(
            fullName = prefs[KEY_FULL_NAME],
            resumeUrl = prefs[KEY_RESUME_URL],
            avatarUri = prefs[KEY_AVATAR_URI],
            favoritePairTime = prefs[KEY_FAVORITE_PAIR_TIME]
        )
    }

    suspend fun get(): Profile = profileFlow.first()

    // сохраняем профиль
    suspend fun save(profile: Profile) {
        context.profileDataStore.edit { prefs ->
            prefs[KEY_FULL_NAME] = profile.fullName.orEmpty()
            prefs[KEY_RESUME_URL] = profile.resumeUrl.orEmpty()
            prefs[KEY_AVATAR_URI] = profile.avatarUri.orEmpty()
            prefs[KEY_FAVORITE_PAIR_TIME] = profile.favoritePairTime.orEmpty()
        }
    }
}
