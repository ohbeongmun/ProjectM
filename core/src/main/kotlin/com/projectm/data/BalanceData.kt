package com.projectm.data

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.JsonValue

/** balance.json 에서 읽은 값. 항목은 단계마다 필요한 만큼 늘린다. */
class BalanceData private constructor(
    val player: PlayerBase,
    /** CharacterId 순서 */
    val characters: List<Character>,
    val controls: Controls,
    val dodge: Dodge,
    val hit: Hit,
    val knockback: Knockback,
    val experience: Experience,
    val levelUpWeights: LevelUpWeights,
    val levelUpFallback: LevelUpFallback,
    val pickups: Pickups,
    val drops: Drops,
    val chest: Chest,
    val bossTiming: BossTiming,
    val slots: Int,
    val minCooldownMultiplier: Float,
    val enemySeparationRate: Float,
    val cameraViewHeight: Float,
    val mapWidth: Int,
    val mapHeight: Int,
    val maxFrameDelta: Float,
) {
    /** 플레이어 기본 능력치 (명세서 4.1). 배율 1.0 = 100% */
    class PlayerBase(
        val maxHp: Float,
        val moveSpeed: Float,
        val attackMultiplier: Float,
        val cooldownMultiplier: Float,
        val areaMultiplier: Float,
        val projectileSpeedMultiplier: Float,
        val armor: Float,
        val pickupRange: Float,
        val collisionRadius: Float,
    )

    /** 캐릭터 (명세서 4.5). 능력치는 같고 시작 무기와 몸 색만 다르다 */
    class Character(
        val id: CharacterId,
        val name: String,
        val nameEn: String,
        val startWeapon: WeaponId,
        val color: Color,
    )

    fun character(id: CharacterId): Character = characters[id.ordinal]

    /** 조이스틱·회피 버튼 크기 (dp, 명세서 4.2·4.3) */
    class Controls(
        val joystickRadiusDp: Float,
        val joystickDeadZoneDp: Float,
        val dodgeButtonDiameterDp: Float,
    )

    /** 회피 (명세서 4.3) */
    class Dodge(
        val duration: Float,
        val distance: Float,
        val invincibleTime: Float,
        val cooldown: Float,
    )

    /** 피격 (명세서 4.4) */
    class Hit(val invincibleTime: Float, val vibrateMs: Int)

    /** 넉백 (명세서 7.5) */
    class Knockback(val stunTime: Float, val resistNormal: Float, val resistElite: Float)

    /** 필요 경험치 = start + step × (레벨 − 1) (명세서 6.1) */
    class Experience(val start: Int, val step: Int)

    /** 레벨업 후보 가중치 (명세서 6.2) */
    class LevelUpWeights(
        val ownedWeapon: Float,
        val ownedPassive: Float,
        val newWeapon: Float,
        val newPassive: Float,
    )

    /** 후보가 없을 때 두 장 (명세서 6.2) */
    class LevelUpFallback(val healRatio: Float, val souls: Int)

    /** 드롭 아이템 끌림·젬 합치기 (명세서 6.1) */
    class Pickups(val pullSpeed: Float, val maxGems: Int)

    /** 처치 시 드롭 (명세서 7.2·7.3). 확률은 0~1 */
    class Drops(
        val normalSoulChance: Float,
        val normalSouls: Int,
        val normalHealChance: Float,
        val healRatio: Float,
        val eliteSouls: Int,
    )

    /** 보물상자 (명세서 5.5) */
    class Chest(val noticeTime: Float, val fallbackSouls: Int)

    /** 보스 등장 시각·제한 시간 (명세서 8.1·8.2, 초) */
    class BossTiming(val appearTime: Float, val timeLimit: Float)

    companion object {
        fun from(root: JsonValue): BalanceData {
            val r = DataReader(DataFile.BALANCE.fileName)
            val player = r.obj(root, "player")
            val characters = r.obj(root, "characters")
            val controls = r.obj(root, "controls")
            val dodge = r.obj(root, "dodge")
            val hit = r.obj(root, "hit")
            val knockback = r.obj(root, "knockback")
            val experience = r.obj(root, "experience")
            val weights = r.obj(root, "levelUpWeights")
            val fallback = r.obj(root, "levelUpFallback")
            val pickups = r.obj(root, "pickups")
            val drops = r.obj(root, "drops")
            val chest = r.obj(root, "chest")
            val bossTiming = r.obj(root, "bossTiming")
            val limits = r.obj(root, "limits")
            val enemies = r.obj(root, "enemies")
            val camera = r.obj(root, "camera")
            val map = r.obj(root, "map")
            val time = r.obj(root, "time")
            return BalanceData(
                player = PlayerBase(
                    maxHp = r.float(player, "maxHp"),
                    moveSpeed = r.float(player, "moveSpeed"),
                    attackMultiplier = r.float(player, "attackMultiplier"),
                    cooldownMultiplier = r.float(player, "cooldownMultiplier"),
                    areaMultiplier = r.float(player, "areaMultiplier"),
                    projectileSpeedMultiplier = r.float(player, "projectileSpeedMultiplier"),
                    armor = r.float(player, "armor"),
                    pickupRange = r.float(player, "pickupRange"),
                    collisionRadius = r.float(player, "collisionRadius"),
                ),
                characters = CharacterId.entries.map { id ->
                    val c = r.obj(characters, id.name)
                    val weapon = r.string(c, "startWeapon")
                    Character(
                        id = id,
                        name = r.string(c, "name"),
                        nameEn = r.string(c, "nameEn"),
                        startWeapon = WeaponId.entries.firstOrNull { it.name == weapon }
                            ?: r.fail(c, "startWeapon", "'$weapon' 는 무기 이름이 아닙니다 (${WeaponId.entries.joinToString()})"),
                        color = r.color(c, "color"),
                    )
                },
                controls = Controls(
                    joystickRadiusDp = r.float(controls, "joystickRadiusDp"),
                    joystickDeadZoneDp = r.float(controls, "joystickDeadZoneDp"),
                    dodgeButtonDiameterDp = r.float(controls, "dodgeButtonDiameterDp"),
                ),
                dodge = Dodge(
                    duration = r.float(dodge, "duration"),
                    distance = r.float(dodge, "distance"),
                    invincibleTime = r.float(dodge, "invincibleTime"),
                    cooldown = r.float(dodge, "cooldown"),
                ),
                hit = Hit(
                    invincibleTime = r.float(hit, "invincibleTime"),
                    vibrateMs = r.int(hit, "vibrateMs"),
                ),
                knockback = Knockback(
                    stunTime = r.float(knockback, "stunTime"),
                    resistNormal = r.float(knockback, "resistNormal"),
                    resistElite = r.float(knockback, "resistElite"),
                ),
                experience = Experience(
                    start = r.int(experience, "start"),
                    step = r.int(experience, "step"),
                ),
                levelUpWeights = LevelUpWeights(
                    ownedWeapon = r.float(weights, "ownedWeapon"),
                    ownedPassive = r.float(weights, "ownedPassive"),
                    newWeapon = r.float(weights, "newWeapon"),
                    newPassive = r.float(weights, "newPassive"),
                ),
                levelUpFallback = LevelUpFallback(
                    healRatio = r.float(fallback, "healRatio"),
                    souls = r.int(fallback, "souls"),
                ),
                pickups = Pickups(
                    pullSpeed = r.float(pickups, "pullSpeed"),
                    maxGems = r.int(pickups, "maxGems"),
                ),
                drops = Drops(
                    normalSoulChance = r.float(drops, "normalSoulChance"),
                    normalSouls = r.int(drops, "normalSouls"),
                    normalHealChance = r.float(drops, "normalHealChance"),
                    healRatio = r.float(drops, "healRatio"),
                    eliteSouls = r.int(drops, "eliteSouls"),
                ),
                chest = Chest(
                    noticeTime = r.float(chest, "noticeTime"),
                    fallbackSouls = r.int(chest, "fallbackSouls"),
                ),
                bossTiming = BossTiming(
                    appearTime = r.float(bossTiming, "appearTime"),
                    timeLimit = r.float(bossTiming, "timeLimit"),
                ),
                slots = r.int(limits, "slots"),
                minCooldownMultiplier = r.float(limits, "minCooldownMultiplier"),
                enemySeparationRate = r.float(enemies, "separationRate"),
                cameraViewHeight = r.float(camera, "viewHeight"),
                mapWidth = r.int(map, "width"),
                mapHeight = r.int(map, "height"),
                maxFrameDelta = r.float(time, "maxFrameDelta"),
            )
        }
    }
}
