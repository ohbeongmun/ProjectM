package com.projectm.game

import com.projectm.config.GameConfig

/** 고를 수 있는 캐릭터 (명세서 7.5). 능력치는 같고 시작 무기와 색만 다르다. 시작 무기는 C2 에서 연결 */
enum class CharacterId(val color: Long) {
    Assassin(GameConfig.ASSASSIN_COLOR),
    Wizard(GameConfig.WIZARD_COLOR),
}
