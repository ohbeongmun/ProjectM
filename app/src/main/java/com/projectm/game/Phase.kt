package com.projectm.game

/**
 * 게임 단계 (명세서 3.1). 게임 세계는 [Playing] 일 때만 움직이고, 게임 루프 코루틴도 그때만 살아 있다.
 * 전환은 GameViewModel.setPhase 한 곳에서만 한다.
 */
enum class Phase { Countdown, Playing, LevelUp, Paused, Result }
