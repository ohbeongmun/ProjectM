package com.projectm.ui

import com.projectm.config.GameConfig
import com.projectm.game.progression.LevelUpChoice
import com.projectm.game.progression.PassiveId
import com.projectm.game.weapons.WeaponId

/**
 * 화면에 보이는 게임 데이터 글자 (무기·패시브 이름·설명). 게임 로직(game/)은 글자를 모르고 UI 만 안다.
 * libGDX판 weapons.json·passives.json 의 한글 문구를 그대로 옮겼다. 레벨 설명은 "그 레벨로 올릴 때" 카드에 보이는 문구.
 */
object UiTexts {

    fun weaponName(id: WeaponId): String = when (id) {
        WeaponId.Dagger -> "단검"
        WeaponId.Slash -> "베기"
        WeaponId.Aura -> "오라"
        WeaponId.HomingOrb -> "유도 구슬"
    }

    /** 무기를 [toLevel] 로 올릴 때 문구 (Lv1 = 무기 설명) */
    fun weaponLevelDesc(id: WeaponId, toLevel: Int): String = when (id) {
        WeaponId.Dagger -> listOf("이동 방향으로 단검을 던진다", "발사 +1", "피해 +5", "발사 +1", "피해 +5")
        WeaponId.Slash -> listOf("이동 방향 앞을 부채꼴로 벤다", "피해 +10", "범위 +20%", "피해 +10", "범위 +20%")
        WeaponId.Aura -> listOf("주변 적에게 계속 피해를 준다", "반경 +0.15", "피해 +3", "반경 +0.15", "피해 +3")
        WeaponId.HomingOrb -> listOf("가까운 적을 쫓는 구슬을 쏜다", "발사 +1", "쿨타임 −0.15초", "발사 +1", "쿨타임 −0.15초")
    }.getOrElse(toLevel - 1) { "" }

    fun passiveName(id: PassiveId): String = when (id) {
        PassiveId.Might -> "힘의 문장"
        PassiveId.Swiftness -> "질풍의 문장"
        PassiveId.Expansion -> "확장의 문장"
        PassiveId.Haste -> "가속의 문장"
    }

    fun passiveDesc(id: PassiveId): String = when (id) {
        PassiveId.Might -> "공격력 +10%"
        PassiveId.Swiftness -> "투사체 속도 +10%"
        PassiveId.Expansion -> "공격 범위 +10%"
        PassiveId.Haste -> "쿨타임 −8%"
    }

    /** 무기의 짝 패시브 (진화 조건). 짝 무기가 아직 없는 패시브는 힌트가 없다 */
    fun pairPassive(id: WeaponId): PassiveId = when (id) {
        WeaponId.Dagger -> PassiveId.Swiftness
        WeaponId.Slash -> PassiveId.Might
        WeaponId.Aura -> PassiveId.Expansion
        WeaponId.HomingOrb -> PassiveId.Haste
    }

    fun healDesc(): String = "최대 체력의 ${(GameConfig.LEVEL_UP_FALLBACK_HEAL_RATIO * 100).toInt()}% 회복"

    fun cardTitle(choice: LevelUpChoice): String = when (choice.kind) {
        LevelUpChoice.Kind.Heal -> "체력 회복"
        LevelUpChoice.Kind.WeaponUp, LevelUpChoice.Kind.NewWeapon -> weaponName(choice.weapon!!)
        LevelUpChoice.Kind.PassiveUp, LevelUpChoice.Kind.NewPassive -> passiveName(choice.passive!!)
    }

    /** "Lv 1 → 2" / "신규" */
    fun cardLevel(choice: LevelUpChoice): String = when (choice.kind) {
        LevelUpChoice.Kind.WeaponUp, LevelUpChoice.Kind.PassiveUp -> "Lv ${choice.fromLevel} → ${choice.toLevel}"
        LevelUpChoice.Kind.NewWeapon, LevelUpChoice.Kind.NewPassive -> "신규"
        LevelUpChoice.Kind.Heal -> ""
    }

    fun cardDesc(choice: LevelUpChoice): String = when (choice.kind) {
        LevelUpChoice.Kind.Heal -> healDesc()
        LevelUpChoice.Kind.WeaponUp, LevelUpChoice.Kind.NewWeapon -> weaponLevelDesc(choice.weapon!!, choice.toLevel)
        LevelUpChoice.Kind.PassiveUp, LevelUpChoice.Kind.NewPassive -> passiveDesc(choice.passive!!)
    }

    /** 상자 알림 문구 (8.5): "단검 Lv4", "체력 회복" */
    fun noticeText(choice: LevelUpChoice): String = when (choice.kind) {
        LevelUpChoice.Kind.WeaponUp, LevelUpChoice.Kind.NewWeapon ->
            "${weaponName(choice.weapon!!)} Lv${choice.toLevel}"
        LevelUpChoice.Kind.PassiveUp, LevelUpChoice.Kind.NewPassive ->
            "${passiveName(choice.passive!!)} Lv${choice.toLevel}"
        LevelUpChoice.Kind.Heal -> "체력 회복"
    }

    /** 카드 아래 진화 힌트. 무기 카드에만 */
    fun cardHint(choice: LevelUpChoice): String = when (choice.kind) {
        LevelUpChoice.Kind.WeaponUp, LevelUpChoice.Kind.NewWeapon ->
            "진화: ${passiveName(pairPassive(choice.weapon!!))} 필요"
        else -> ""
    }
}
