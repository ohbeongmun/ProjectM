package com.projectm.data

/** assets/data/ 안의 밸런스 데이터 파일 9종 (명세서 2.2). */
enum class DataFile(val fileName: String) {
    BALANCE("balance.json"),
    WEAPONS("weapons.json"),
    PASSIVES("passives.json"),
    ENEMIES("enemies.json"),
    ELITES("elites.json"),
    BOSS("boss.json"),
    SPAWN("spawn.json"),
    UPGRADES("upgrades.json"),
    MAP("map.json"),
}
