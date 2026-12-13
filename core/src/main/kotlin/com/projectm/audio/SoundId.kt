package com.projectm.audio

/**
 * 효과음 ID (명세서 12장). [fileName] 은 `assets/audio/sfx/` 안의 파일 이름(확장자 제외).
 * 임시 이름이다. 사운드 문서(ProjectM_SoundSpec.md)를 받으면 그 ID·파일 이름으로 바꾼다.
 */
enum class SoundId(val fileName: String) {
    UiClick("ui_click"),
    UpgradeBuy("upgrade_buy"),
    PlayerHit("player_hit"),
    Dodge("dodge"),
    EnemyDie("enemy_die"),
    PickupExp("pickup_exp"),
    PickupSoul("pickup_soul"),
    PickupHeal("pickup_heal"),
    ChestOpen("chest_open"),
    LevelUp("level_up"),
    Evolve("evolve"),
    BossAppear("boss_appear"),
    Victory("victory"),
    Defeat("defeat"),
}
