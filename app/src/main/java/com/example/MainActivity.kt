package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MultiplayerRole
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MultiplayerLobbyScreen
import com.example.ui.screens.SeasonLevelScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.navigationBars())
        }

        setContent {
            MyApplicationTheme {
                val vm: GameViewModel = viewModel()
                val screen by vm.currentScreen.collectAsStateWithLifecycle()
                val profile by vm.profile.collectAsStateWithLifecycle()
                val selectedSeasonId by vm.selectedSeasonId.collectAsStateWithLifecycle()
                val mpState by vm.multiplayerState.collectAsStateWithLifecycle()
                val worldState by vm.worldState.collectAsStateWithLifecycle()
                val lastCoins by vm.lastAwardedCoins.collectAsStateWithLifecycle()
                val controlledSoloId by vm.controlledSoloPlayerId.collectAsStateWithLifecycle()

                AnimatedContent(
                    targetState = screen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_nav"
                ) { target ->
                    when (target) {
                        AppScreen.Home -> HomeScreen(
                            profile = profile,
                            onPlaySolo = { vm.navigateTo(AppScreen.SeasonSelect) },
                            onMultiplayer = { vm.navigateTo(AppScreen.MultiplayerLobby) },
                            onShop = { vm.navigateTo(AppScreen.Shop) },
                            onSettings = { vm.navigateTo(AppScreen.Settings) }
                        )
                        AppScreen.SeasonSelect -> SeasonLevelScreen(
                            profile = profile,
                            selectedSeasonId = selectedSeasonId,
                            onSelectSeason = vm::selectSeason,
                            onToggleSoloCompanion = vm::setSoloDuoCompanion,
                            onPlayLevel = vm::startSoloLevel,
                            onBack = vm::goBackHome
                        )
                        AppScreen.Shop -> ShopScreen(
                            profile = profile,
                            onSelectOrBuyCharacter = vm::buyOrSelectCharacter,
                            onSelectOrBuyColor = vm::buyOrSelectColor,
                            onSelectOrBuyAccessory = vm::buyOrSelectAccessory,
                            onBack = vm::goBackHome
                        )
                        AppScreen.Settings -> SettingsScreen(
                            profile = profile,
                            onUpdateName = vm::updatePlayerName,
                            onToggleShowNames = vm::setShowNamesAbovePlayers,
                            onToggleSound = vm::setSoundEnabled,
                            onToggleHaptics = vm::setHapticsEnabled,
                            onToggleSoloCompanion = vm::setSoloDuoCompanion,
                            onHudOpacityChange = vm::setHudOpacity,
                            onHudScaleChange = vm::setHudScale,
                            onBack = vm::goBackHome
                        )
                        AppScreen.MultiplayerLobby -> MultiplayerLobbyScreen(
                            profile = profile,
                            mpState = mpState,
                            onHostRoom = vm::hostRoom,
                            onJoinIp = vm::joinRoom,
                            onRefreshRooms = vm::refreshRooms,
                            onSelectHostLevel = vm::selectHostLevel,
                            onStartMatch = vm::startMultiplayerMatch,
                            onLeaveLobby = vm::leaveLobby
                        )
                        is AppScreen.Gameplay -> GameScreen(
                            levelId = target.levelId,
                            isMultiplayer = target.isMultiplayer,
                            isHost = mpState.role == MultiplayerRole.HOST,
                            localPlayerId = vm.localPlayerId,
                            controlledSoloPlayerId = controlledSoloId,
                            profile = profile,
                            worldState = worldState,
                            lastAwardedCoins = lastCoins,
                            onInputChanged = vm::updateInput,
                            onSwitchSoloCat = vm::switchSoloControlledCat,
                            onRestart = vm::restartCurrentLevel,
                            onNextLevel = vm::goToNextLevel,
                            onExit = vm::exitGameplay
                        )
                    }
                }
            }
        }
    }
}
