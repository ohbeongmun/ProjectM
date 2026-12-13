package com.projectm.ui

import com.projectm.data.BalanceData
import com.projectm.data.PassiveData
import com.projectm.data.UpgradeData
import com.projectm.data.WeaponData

/**
 * 화면에 보이는 모든 문구 (명세서 11.1).
 * 한글 글꼴이 있으면 한글, 없으면 영어 임시 문구를 쓴다.
 * 한글 문구에 쓰인 글자는 [koreanChars] 에 모아 두고, 글꼴을 만들 때 그 글자만 미리 만든다.
 * 문구를 조합하는 함수들은 패널을 열 때나 값이 바뀔 때만 부른다 (매 프레임 X).
 */
class Texts(val korean: Boolean) {

    private val chars = StringBuilder()

    /** 한글 문구 [ko] 와 영어 문구 [en] 중 하나 */
    private fun t(ko: String, en: String): String {
        chars.append(ko)
        return if (korean) ko else en
    }

    // 메인 메뉴 (11.6)
    val appTitle = "Project M"
    val menuStart = t("게임 시작", "Start")
    val menuUpgrades = t("영구 강화", "Upgrades")
    val menuSettings = t("설정", "Settings")
    val menuQuit = t("종료", "Quit")
    val quitAppConfirm = t("게임을 종료할까요?", "Quit the game?")
    val yes = t("예", "Yes")
    val no = t("아니오", "No")
    val back = t("뒤로", "Back")
    val close = t("닫기", "Close")

    // 영구 강화 패널 (10.2)
    val upgradesTitle = t("영구 강화", "Upgrades")
    private val ownedSoulsTemplate = t("보유 소울  {0}", "Souls  {0}")
    private val upgradeLevelTemplate = t("단계 {0}/{1}", "Level {0}/{1}")
    private val buyTemplate = t("구매  {0} 소울", "Buy  {0} souls")
    val maxed = t("최대 단계", "MAX")

    // 캐릭터 선택
    val selectTitle = t("캐릭터 선택", "Choose a character")
    private val startWeaponTemplate = t("시작 무기: {0}", "Starts with {0}")

    // 설정
    val settingsTitle = t("설정", "Settings")
    val bgmVolume = t("배경음", "Music")
    val sfxVolume = t("효과음", "Sound")
    val vibrationOn = t("진동: 켜짐", "Vibration: On")
    val vibrationOff = t("진동: 꺼짐", "Vibration: Off")

    // 일시정지 창 (11.3)
    val pauseTitle = t("일시정지", "Paused")
    val resume = t("계속하기", "Resume")
    val recipes = t("조합표", "Evolutions")
    val quitRun = t("나가기", "Quit")
    val quitRunConfirm = t("나가면 패배로 처리됩니다. 나갈까요?", "Quitting counts as a defeat. Quit?")
    val recipesTitle = t("진화 조합표", "Evolutions")
    val recipesHint = t("무기 Lv5 + 짝 패시브 보유", "Weapon Lv5 + its paired passive")
    val evolvedTag = t("진화", "EVO")
    private val recipeTemplate = t("{0} Lv5 + {1}  →  {2}", "{0} Lv5 + {1}  ->  {2}")

    // 테스트 영역 (11.4, 디버그 빌드 전용)
    val testButton = t("테스트", "Test")
    val testTitle = t("테스트 (디버그 빌드 전용)", "Test (debug build only)")
    val testInvincibleOn = t("무적: 켜짐", "Invincible: On")
    val testInvincibleOff = t("무적: 꺼짐", "Invincible: Off")
    val testStatsOn = t("FPS·적 수 표시: 켜짐", "FPS/enemies: On")
    val testStatsOff = t("FPS·적 수 표시: 꺼짐", "FPS/enemies: Off")
    val testAddMinute = t("시간 +1분", "Time +1 min")
    val testSummonBoss = t("보스 즉시 소환", "Summon boss")
    /** FPS·적 수 표시 (화면 왼쪽 위) */
    val statsEnemies = t("적", "Enemies")
    val statsBullets = t("탄", "Bullets")

    // 결과 화면 (11.5)
    val victory = t("승리", "VICTORY")
    val defeat = t("패배", "DEFEAT")
    private val resultTimeTemplate = t("시간  {0}", "Time  {0}")
    private val resultKillsTemplate = t("처치  {0}", "Kills  {0}")
    private val resultSoulsTemplate = t("획득 소울  {0}", "Souls  +{0}")
    val toMainMenu = t("메인 메뉴로", "Main menu")

    // 레벨업 패널 (6.2)
    val levelUpTitle = t("레벨 업", "LEVEL UP")
    val evolve = t("진화", "EVOLVE")
    val newItem = t("신규", "NEW")
    private val levelChangeTemplate = t("Lv {0} → {1}", "Lv {0} -> {1}")
    private val weaponHintTemplate = t("진화: {0} 필요", "Evolves with {0}")
    private val passiveHintTemplate = t("{0} 진화 재료", "Evolves {0}")
    val heal = t("체력 회복", "Heal")
    private val healDescTemplate = t("최대 체력의 {0}% 회복", "Restore {0}% of max HP")
    val souls = t("소울", "Souls")
    private val soulsDescTemplate = t("소울 +{0}", "+{0} souls")

    // 상자 알림 (5.5)
    private val evolvedNoticeTemplate = t("진화! {0}", "Evolved! {0}")

    /** 글꼴을 만들 때 미리 만들 한글 글자 (문구 + 데이터 이름·설명) */
    val koreanChars: String get() = chars.toString()

    /** 데이터(무기·패시브·캐릭터)의 한글 이름·설명도 글꼴에 넣는다 */
    fun addDataChars(weapons: WeaponData, passives: PassiveData, balance: BalanceData, upgrades: UpgradeData) {
        for (c in balance.characters) chars.append(c.name)
        for (u in upgrades.all()) chars.append(u.name)
        chars.append("−")
        for (info in weapons.all()) {
            chars.append(info.name)
            for (d in info.levelDesc) chars.append(d)
            chars.append(info.evolution.name).append(info.evolution.desc)
        }
        for (info in passives.all()) chars.append(info.name).append(info.desc)
    }

    // ---- 데이터 이름 ----
    fun name(info: WeaponData.Info): String = if (korean) info.name else info.nameEn
    fun name(info: PassiveData.Info): String = if (korean) info.name else info.nameEn
    fun name(c: BalanceData.Character): String = if (korean) c.name else c.nameEn
    fun name(u: UpgradeData.Info): String = if (korean) u.name else u.nameEn
    fun evolutionName(info: WeaponData.Info): String = if (korean) info.evolution.name else info.evolution.nameEn
    fun evolutionDesc(info: WeaponData.Info): String = if (korean) info.evolution.desc else info.evolution.descEn
    fun desc(info: PassiveData.Info): String = if (korean) info.desc else info.descEn

    /** 무기를 [toLevel] 로 올릴 때 문구 (Lv1 = 무기 설명) */
    fun levelDesc(info: WeaponData.Info, toLevel: Int): String {
        val list = if (korean) info.levelDesc else info.levelDescEn
        return list[(toLevel - 1).coerceIn(0, list.size - 1)]
    }

    // ---- 조합 문구 ----
    fun startWeapon(weaponName: String) = fill(startWeaponTemplate, weaponName)
    fun recipe(weapon: String, passive: String, evolved: String) = fill(recipeTemplate, weapon, passive, evolved)
    fun resultTime(time: String) = fill(resultTimeTemplate, time)
    fun resultKills(kills: Int) = fill(resultKillsTemplate, kills)
    fun resultSouls(souls: Int) = fill(resultSoulsTemplate, souls)
    fun levelChange(from: Int, to: Int) = fill(levelChangeTemplate, from, to)
    fun weaponHint(passiveName: String) = fill(weaponHintTemplate, passiveName)
    fun passiveHint(weaponName: String) = fill(passiveHintTemplate, weaponName)
    fun healDesc(percent: Int) = fill(healDescTemplate, percent)
    fun soulsDesc(souls: Int) = fill(soulsDescTemplate, souls)
    fun evolvedNotice(name: String) = fill(evolvedNoticeTemplate, name)
    fun levelText(name: String, level: Int) = "$name Lv $level"
    fun ownedSouls(souls: Int) = fill(ownedSoulsTemplate, souls)
    fun upgradeLevel(level: Int, max: Int) = fill(upgradeLevelTemplate, level, max)
    fun buy(cost: Int) = fill(buyTemplate, cost)

    /** 테스트 버튼: 누른 횟수가 있으면 "레벨 +1  (2)" */
    fun withCount(label: String, count: Int) = if (count > 0) "$label  ($count)" else label

    /**
     * 강화 효과 문구. [total] 은 누적 값 (0.15 = 15%, 또는 더하는 값).
     * 예: "+15%", "−9%", "+30"
     */
    fun upgradeEffect(info: UpgradeData.Info, total: Float): String {
        val sign = if (info.reduce) (if (korean) "−" else "-") else "+"
        return if (info.percent) sign + Math.round(total * 100f) + "%" else sign + Math.round(total)
    }

    private fun fill(template: String, vararg args: Any): String {
        var s = template
        for (i in args.indices) s = s.replace("{$i}", args[i].toString())
        return s
    }
}
