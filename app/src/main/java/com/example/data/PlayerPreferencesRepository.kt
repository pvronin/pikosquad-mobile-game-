package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.PlayerProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class PlayerPreferencesRepository(context: Context) {

    private object Keys {
        const val PREFS_NAME = "pikosquad_prefs"
        const val PLAYER_NAME = "player_name"
        const val COINS = "coins"
        const val SELECTED_CHARACTER = "selected_character"
        const val SELECTED_COLOR = "selected_color"
        const val SELECTED_ACCESSORY = "selected_accessory"
        const val UNLOCKED_CHARACTERS = "unlocked_characters"
        const val UNLOCKED_COLORS = "unlocked_colors"
        const val UNLOCKED_ACCESSORIES = "unlocked_accessories"
        const val CLEARED_STAGES = "cleared_stages"
        const val SHOW_NAMES_ABOVE_PLAYERS = "show_names_above_players"
        const val SOUND_ENABLED = "sound_enabled"
        const val HAPTICS_ENABLED = "haptics_enabled"
        const val SOLO_DUO_COMPANION = "solo_duo_companion"
        const val HUD_OPACITY = "hud_opacity"
        const val HUD_SCALE = "hud_scale"
    }

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(Keys.PREFS_NAME, Context.MODE_PRIVATE)

    private val lock = Any()
    private val _profileFlow = MutableStateFlow(readProfile())
    val profileFlow: Flow<PlayerProfile> = _profileFlow.asStateFlow()

    private fun readProfile(): PlayerProfile {
        return PlayerProfile(
            playerName = prefs.getString(Keys.PLAYER_NAME, null) ?: "بازیکن ۱",
            coins = prefs.getInt(Keys.COINS, 200),
            selectedCharacterId = prefs.getString(Keys.SELECTED_CHARACTER, null) ?: "cat",
            selectedColorId = prefs.getString(Keys.SELECTED_COLOR, null) ?: "orange",
            selectedAccessoryId = prefs.getString(Keys.SELECTED_ACCESSORY, null) ?: "none",
            unlockedCharacterIds = prefs.getStringSet(Keys.UNLOCKED_CHARACTERS, null)?.toSet()
                ?: setOf("cat", "wolf", "koala"),
            unlockedColorIds = prefs.getStringSet(Keys.UNLOCKED_COLORS, null)?.toSet()
                ?: setOf("orange", "blue", "coral", "mint"),
            unlockedAccessoryIds = prefs.getStringSet(Keys.UNLOCKED_ACCESSORIES, null)?.toSet()
                ?: setOf("none"),
            clearedStageIds = prefs.getStringSet(Keys.CLEARED_STAGES, null)?.toSet()
                ?: emptySet(),
            showNamesAbovePlayers = prefs.getBoolean(Keys.SHOW_NAMES_ABOVE_PLAYERS, true),
            soundEnabled = prefs.getBoolean(Keys.SOUND_ENABLED, true),
            hapticsEnabled = prefs.getBoolean(Keys.HAPTICS_ENABLED, true),
            soloDuoCompanion = prefs.getBoolean(Keys.SOLO_DUO_COMPANION, true),
            hudOpacity = prefs.getFloat(Keys.HUD_OPACITY, 0.45f).coerceIn(0.15f, 1.0f),
            hudScale = prefs.getFloat(Keys.HUD_SCALE, 0.85f).coerceIn(0.65f, 1.35f)
        )
    }

    private suspend fun editProfile(block: (SharedPreferences.Editor) -> Unit) {
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val editor = prefs.edit()
                block(editor)
                editor.apply()
                _profileFlow.value = readProfile()
            }
        }
    }

    suspend fun updatePlayerName(name: String) {
        val clean = name.trim().take(16).ifEmpty { "بازیکن" }
        editProfile { it.putString(Keys.PLAYER_NAME, clean) }
    }

    suspend fun setShowNamesAbovePlayers(show: Boolean) {
        editProfile { it.putBoolean(Keys.SHOW_NAMES_ABOVE_PLAYERS, show) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        editProfile { it.putBoolean(Keys.SOUND_ENABLED, enabled) }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        editProfile { it.putBoolean(Keys.HAPTICS_ENABLED, enabled) }
    }

    suspend fun setSoloDuoCompanion(enabled: Boolean) {
        editProfile { it.putBoolean(Keys.SOLO_DUO_COMPANION, enabled) }
    }

    suspend fun setHudOpacity(opacity: Float) {
        editProfile { it.putFloat(Keys.HUD_OPACITY, opacity.coerceIn(0.15f, 1.0f)) }
    }

    suspend fun setHudScale(scale: Float) {
        editProfile { it.putFloat(Keys.HUD_SCALE, scale.coerceIn(0.65f, 1.35f)) }
    }

    suspend fun purchaseCharacter(characterId: String, price: Int): Boolean {
        var success = false
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val currentCoins = prefs.getInt(Keys.COINS, 200)
                val unlocked = prefs.getStringSet(Keys.UNLOCKED_CHARACTERS, null)?.toSet()
                    ?: setOf("cat", "wolf", "koala")
                val editor = prefs.edit()
                if (characterId in unlocked) {
                    editor.putString(Keys.SELECTED_CHARACTER, characterId)
                    success = true
                } else if (currentCoins >= price) {
                    editor.putInt(Keys.COINS, currentCoins - price)
                    editor.putStringSet(Keys.UNLOCKED_CHARACTERS, unlocked + characterId)
                    editor.putString(Keys.SELECTED_CHARACTER, characterId)
                    success = true
                }
                if (success) {
                    editor.apply()
                    _profileFlow.value = readProfile()
                }
            }
        }
        return success
    }

    suspend fun purchaseColor(colorId: String, price: Int): Boolean {
        var success = false
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val currentCoins = prefs.getInt(Keys.COINS, 200)
                val unlocked = prefs.getStringSet(Keys.UNLOCKED_COLORS, null)?.toSet()
                    ?: setOf("orange", "blue", "coral", "mint")
                val editor = prefs.edit()
                if (colorId in unlocked) {
                    editor.putString(Keys.SELECTED_COLOR, colorId)
                    success = true
                } else if (currentCoins >= price) {
                    editor.putInt(Keys.COINS, currentCoins - price)
                    editor.putStringSet(Keys.UNLOCKED_COLORS, unlocked + colorId)
                    editor.putString(Keys.SELECTED_COLOR, colorId)
                    success = true
                }
                if (success) {
                    editor.apply()
                    _profileFlow.value = readProfile()
                }
            }
        }
        return success
    }

    suspend fun purchaseAccessory(accessoryId: String, price: Int): Boolean {
        var success = false
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val currentCoins = prefs.getInt(Keys.COINS, 200)
                val unlocked = prefs.getStringSet(Keys.UNLOCKED_ACCESSORIES, null)?.toSet()
                    ?: setOf("none")
                val editor = prefs.edit()
                if (accessoryId in unlocked) {
                    editor.putString(Keys.SELECTED_ACCESSORY, accessoryId)
                    success = true
                } else if (currentCoins >= price) {
                    editor.putInt(Keys.COINS, currentCoins - price)
                    editor.putStringSet(Keys.UNLOCKED_ACCESSORIES, unlocked + accessoryId)
                    editor.putString(Keys.SELECTED_ACCESSORY, accessoryId)
                    success = true
                }
                if (success) {
                    editor.apply()
                    _profileFlow.value = readProfile()
                }
            }
        }
        return success
    }

    suspend fun recordStageClear(stageId: String, baseReward: Int): Int {
        var awarded = 0
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val cleared = prefs.getStringSet(Keys.CLEARED_STAGES, null)?.toSet() ?: emptySet()
                val currentCoins = prefs.getInt(Keys.COINS, 200)
                awarded = if (stageId in cleared) baseReward / 2 else baseReward
                prefs.edit()
                    .putInt(Keys.COINS, currentCoins + awarded)
                    .putStringSet(Keys.CLEARED_STAGES, cleared + stageId)
                    .apply()
                _profileFlow.value = readProfile()
            }
        }
        return awarded
    }
}
