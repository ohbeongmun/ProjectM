package com.projectm.game

/**
 * GameScreen 상태 (명세서 3.1). Playing 외에는 게임 세계 업데이트를 멈춘다.
 * 보물상자는 게임을 멈추지 않으므로 상태가 없다 (5.5).
 */
enum class GameState {
    Playing,
    LevelUp,
    Paused,
    Result,
}
