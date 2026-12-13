package com.projectm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.projectm.config.GameConfig
import com.projectm.game.CharacterId
import com.projectm.ui.screens.CharacterSelectScreen
import com.projectm.ui.screens.GameScreen
import com.projectm.ui.screens.MainMenuScreen

/** 앱의 화면 (명세서 3장). Navigation 라이브러리 없이 이 값 하나로 전환한다 */
enum class AppScreen { Menu, CharacterSelect, Game }

/**
 * 화면 전환 상태를 가진 최상위 컴포저블 (명세서 4.1).
 * - [screen]: 지금 화면
 * - [character]: 고른 캐릭터
 * - [runToken]: 캐릭터를 고를 때마다 1 증가. GameScreen 이 새 판을 시작할지 판단하는 데 쓴다
 * 셋 다 rememberSaveable 이라 액티비티가 다시 만들어져도 유지된다.
 */
@Composable
fun ProjectMApp(onQuitApp: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(AppScreen.Menu) }
    var character by rememberSaveable { mutableStateOf(CharacterId.Assassin) }
    var runToken by rememberSaveable { mutableIntStateOf(0) }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Box(Modifier.fillMaxSize().background(Color(GameConfig.FLOOR_COLOR))) {
            when (screen) {
                AppScreen.Menu -> MainMenuScreen(
                    onStart = { screen = AppScreen.CharacterSelect },
                    onQuitApp = onQuitApp,
                )
                AppScreen.CharacterSelect -> CharacterSelectScreen(
                    onSelect = { picked ->
                        character = picked
                        runToken++
                        screen = AppScreen.Game
                    },
                    onBack = { screen = AppScreen.Menu },
                )
                AppScreen.Game -> GameScreen(
                    character = character,
                    runToken = runToken,
                    onExit = { screen = AppScreen.Menu },
                )
            }
        }
    }
}
