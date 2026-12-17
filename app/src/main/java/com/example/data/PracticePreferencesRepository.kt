package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.practiceDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "mathspark_practice_prefs"
)

class PracticePreferencesRepository(private val context: Context) {
  private object Keys {
    val ENABLED_OPERATIONS = stringSetPreferencesKey("enabled_operations")
    val DIFFICULTY = stringPreferencesKey("difficulty")
    val TIMED_MODE = booleanPreferencesKey("timed_mode")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
  }

  val settingsFlow: Flow<PracticeSettings> = context.practiceDataStore.data.map { prefs ->
    val opNames = prefs[Keys.ENABLED_OPERATIONS]
    val operations = opNames
      ?.mapNotNull { name -> MathOperation.entries.firstOrNull { it.name == name } }
      ?.toSet()
      ?.takeIf { it.isNotEmpty() }
      ?: MathOperation.entries.toSet()

    val difficulty = prefs[Keys.DIFFICULTY]
      ?.let { name -> DifficultyLevel.entries.firstOrNull { it.name == name } }
      ?: DifficultyLevel.CHALLENGER

    PracticeSettings(
      enabledOperations = operations,
      difficulty = difficulty,
      timedMode = prefs[Keys.TIMED_MODE] ?: true,
      hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
    )
  }

  suspend fun toggleOperation(operation: MathOperation) {
    context.practiceDataStore.edit { prefs ->
      val current = prefs[Keys.ENABLED_OPERATIONS]
        ?.mapNotNull { name -> MathOperation.entries.firstOrNull { it.name == name } }
        ?.toMutableSet()
        ?: MathOperation.entries.toMutableSet()

      if (operation in current) {
        if (current.size > 1) {
          current.remove(operation)
        }
      } else {
        current.add(operation)
      }
      prefs[Keys.ENABLED_OPERATIONS] = current.map { it.name }.toSet()
    }
  }

  suspend fun setOnlyOperation(operation: MathOperation) {
    context.practiceDataStore.edit { prefs ->
      prefs[Keys.ENABLED_OPERATIONS] = setOf(operation.name)
    }
  }

  suspend fun setDifficulty(difficulty: DifficultyLevel) {
    context.practiceDataStore.edit { prefs ->
      prefs[Keys.DIFFICULTY] = difficulty.name
    }
  }

  suspend fun setTimedMode(enabled: Boolean) {
    context.practiceDataStore.edit { prefs ->
      prefs[Keys.TIMED_MODE] = enabled
    }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.practiceDataStore.edit { prefs ->
      prefs[Keys.HAPTICS_ENABLED] = enabled
    }
  }
}
