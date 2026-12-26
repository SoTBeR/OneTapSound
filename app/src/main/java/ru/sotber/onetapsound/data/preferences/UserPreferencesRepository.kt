package ru.sotber.onetapsound.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.sotber.onetapsound.domain.model.ButtonLabelSanitizer

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val APP_THEME = stringPreferencesKey("app_theme")
        val PRIMARY_BUTTON_LABEL = stringPreferencesKey("primary_button_label")
    }

    fun observeAppTheme(): Flow<AppTheme> = dataStore.data.map { prefs ->
        AppTheme.fromStorageKey(prefs[Keys.APP_THEME])
    }

    suspend fun setAppTheme(theme: AppTheme) {
        dataStore.edit { prefs ->
            prefs[Keys.APP_THEME] = theme.storageKey
        }
    }

    fun observePrimaryButtonLabel(): Flow<String> = dataStore.data.map { prefs ->
        ButtonLabelSanitizer.sanitize(prefs[Keys.PRIMARY_BUTTON_LABEL].orEmpty())
    }

    suspend fun setPrimaryButtonLabel(rawLabel: String) {
        val sanitized = ButtonLabelSanitizer.sanitize(rawLabel)
        dataStore.edit { prefs ->
            if (sanitized.isEmpty()) {
                prefs.remove(Keys.PRIMARY_BUTTON_LABEL)
            } else {
                prefs[Keys.PRIMARY_BUTTON_LABEL] = sanitized
            }
        }
    }
}
