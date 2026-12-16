package com.projectm.config

/**
 * 모든 밸런스·조작 수치 (명세서 1장 3번). 다른 파일에는 숫자를 직접 쓰지 않는다.
 * 값은 사용자가 요청할 때만 바꾼다 (16장). 단위: 거리 u, 시간 초, 화면 크기 dp.
 * 색은 0xAARRGGBB (게임 로직이 Compose 를 import 하지 않도록 숫자로 둔다).
 * libGDX판의 assets/data 폴더 JSON 값을 그대로 옮겼다 (C2).
 */
object GameConfig {

    // ---- 맵·카메라 (2장, 10.1) ----
    const val MAP_WIDTH = 40f
    const val MAP_HEIGHT = 40f
    /** 화면에 보이는 세로 길이. 가로는 화면 비율에 따름 */
    const val CAMERA_VIEW_HEIGHT = 11.25f

    // ---- 시간 (2장) ----
    /** 게임 루프 한 프레임 시간 상한 (1/30초) */
    const val MAX_FRAME_DT = 1f / 30f

    // ---- 플레이어 기본 능력치 (7.1) ----
    const val PLAYER_MAX_HP = 100f
    const val PLAYER_MOVE_SPEED = 2.0f
    const val PLAYER_ATTACK_MULTIPLIER = 1.0f
    const val PLAYER_COOLDOWN_MULTIPLIER = 1.0f
    const val PLAYER_AREA_MULTIPLIER = 1.0f
    const val PLAYER_PROJECTILE_SPEED_MULTIPLIER = 1.0f
    const val PLAYER_ARMOR = 0f
    const val PLAYER_PICKUP_RANGE = 0.8f
    const val PLAYER_RADIUS = 0.3f
    /** 쿨타임 배율 최소값 (7.1) */
    const val MIN_COOLDOWN_MULTIPLIER = 0.4f
    /** 받는 피해 최소값 (7.1) */
    const val MIN_DAMAGE_TAKEN = 1f

    // ---- 조작 (7.2, 7.3) ----
    /** 조이스틱 반경 (dp). 방향만 쓰고 항상 최고 속도 */
    const val JOYSTICK_RADIUS_DP = 60f
    /** 중심에서 이 안쪽은 멈춤 (dp) */
    const val JOYSTICK_DEAD_ZONE_DP = 10f
    const val DODGE_BUTTON_DIAMETER_DP = 80f

    // ---- 회피 (7.3) ----
    const val DODGE_DURATION = 0.2f
    const val DODGE_DISTANCE = 1.6f
    const val DODGE_INVINCIBLE_TIME = 0.3f
    const val DODGE_COOLDOWN = 3.0f

    // ---- 피격 (7.4) ----
    const val HIT_INVINCIBLE_TIME = 1.0f
    const val HIT_VIBRATE_MS = 40L

    // ---- 넉백·적끼리 밀어내기 (10.5) ----
    /** 넉백 중 추적 정지 시간 */
    const val KNOCKBACK_STUN_TIME = 0.15f
    const val KNOCKBACK_RESIST_NORMAL = 0.0f
    /** 적끼리 밀어내는 세기 (초당 겹침 해소 비율). 명세서에 없어 libGDX판에서 임의로 정한 값 */
    const val ENEMY_SEPARATION_RATE = 12.0f
    /** 공간 분할 칸 크기 (u). 적 지름보다 크게 */
    const val GRID_CELL_SIZE = 1f

    // ---- 경험치 (9.1) ----
    /** 레벨 n → n+1 필요 경험치 = START + STEP × (n − 1) */
    const val EXP_START = 10
    const val EXP_STEP = 20
    /** 끌림 속도 (u/초) */
    const val PICKUP_PULL_SPEED = 10f
    /** 맵 위 경험치 젬 최대 수. 넘으면 오래된 젬부터 합친다 */
    const val MAX_GEMS = 150

    // ---- 레벨업 (9.2) ----
    const val LEVEL_UP_CARD_COUNT = 3
    const val WEIGHT_OWNED_WEAPON = 3f
    const val WEIGHT_OWNED_PASSIVE = 3f
    const val WEIGHT_NEW_WEAPON = 2f
    const val WEIGHT_NEW_PASSIVE = 2f
    /** 후보가 없을 때 "체력 회복" 카드의 회복 비율 */
    const val LEVEL_UP_FALLBACK_HEAL_RATIO = 0.3f
    /** 무기·패시브 합쳐 슬롯 수 (8.1) */
    const val SLOT_COUNT = 6

    // ---- 보물상자 (8.5) ----
    /** 상자 알림을 보여 주는 시간 (ms) */
    const val CHEST_NOTICE_MS = 2000L
    /** 상자 그림 반 변 길이 (정사각형). 닿는 거리에도 더한다 */
    const val CHEST_HALF_SIZE = 0.25f

    // ---- 드롭 (10.2) ----
    /** 일반 적 회복 아이템 확률 (0.5%) */
    const val NORMAL_HEAL_CHANCE = 0.005f
    /** 회복 아이템 회복량 (최대 체력 비율) */
    const val HEAL_ITEM_RATIO = 0.2f

    // ---- 일반 적 A~D (10.2) ----
    class EnemySpec(
        val id: String,
        val hp: Float,
        val speed: Float,
        val contactDamage: Float,
        val exp: Int,
        val radius: Float,
        val color: Long,
    )

    val ENEMY_A = EnemySpec("A", hp = 10f, speed = 1.2f, contactDamage = 10f, exp = 1, radius = 0.3f, color = 0xFFE04848)
    val ENEMY_B = EnemySpec("B", hp = 25f, speed = 1.68f, contactDamage = 16f, exp = 2, radius = 0.3f, color = 0xFFF08C28)
    val ENEMY_C = EnemySpec("C", hp = 60f, speed = 0.96f, contactDamage = 20f, exp = 3, radius = 0.3f, color = 0xFF9050D0)
    val ENEMY_D = EnemySpec("D", hp = 100f, speed = 1.44f, contactDamage = 24f, exp = 5, radius = 0.3f, color = 0xFF8C1E1E)

    // ---- 정예 A~D (10.3). 일정이 밀려 패턴은 빼고 체력 높은 큰 적으로만 둔다 (17장) ----
    /** 원본 일반 적 능력치에 곱하는 배율 */
    const val ELITE_HP_MULT = 15f
    const val ELITE_SPEED_MULT = 0.8f
    const val ELITE_CONTACT_MULT = 2f
    const val ELITE_EXP_MULT = 10
    /** 정예 충돌 반경 */
    const val ELITE_RADIUS = 0.5f
    /** 정예 그리기 반경(지름 1.5u)과 흰 테두리 굵기 */
    const val ELITE_DRAW_RADIUS = 0.75f
    const val ELITE_BORDER_WIDTH = 0.1f
    const val KNOCKBACK_RESIST_ELITE = 0.5f

    private fun eliteOf(base: EnemySpec) = EnemySpec(
        id = "E${base.id}",
        hp = base.hp * ELITE_HP_MULT,
        speed = base.speed * ELITE_SPEED_MULT,
        contactDamage = base.contactDamage * ELITE_CONTACT_MULT,
        exp = base.exp * ELITE_EXP_MULT,
        radius = ELITE_RADIUS,
        color = base.color,
    )

    val ELITE_A = eliteOf(ENEMY_A)
    val ELITE_B = eliteOf(ENEMY_B)
    val ELITE_C = eliteOf(ENEMY_C)
    val ELITE_D = eliteOf(ENEMY_D)

    /** [time] 초에 정예 [enemy] 한 마리가 나온다 (한 판 최대 7마리) */
    class EliteSpawn(val time: Float, val enemy: EnemySpec)

    val ELITE_SPAWNS = listOf(
        EliteSpawn(60f, ELITE_A),
        EliteSpawn(120f, ELITE_A),
        EliteSpawn(180f, ELITE_B),
        EliteSpawn(240f, ELITE_B),
        EliteSpawn(300f, ELITE_C),
        EliteSpawn(360f, ELITE_C),
        EliteSpawn(420f, ELITE_D),
    )

    // ---- 최종 보스 (8장). 일정이 밀려 낙하 장판 패턴은 뿔다 (17장): 돌진·원형 탄막·조준 연사 3종 ----
    /** 본체: 충돌 반경 0.6, 그리는 반경은 [BOSS_DRAW_RADIUS] */
    val BOSS = EnemySpec("Boss", hp = 8000f, speed = 1.1f, contactDamage = 30f, exp = 0, radius = 0.6f, color = 0xFF5A2A8C)
    const val BOSS_DRAW_RADIUS = 1.0f
    const val BOSS_BORDER_WIDTH = 0.12f
    /** 보스 등장 시각(초, 480 = 8:00)과 등장 후 제한 시간(초). 넘으면 패배 */
    const val BOSS_APPEAR_TIME = 480f
    const val BOSS_TIME_LIMIT = 180f
    /** 보스 탄 반경 (지름 0.2u) */
    const val BOSS_BULLET_RADIUS = 0.1f
    /** 체력 비율이 이 아래가 되면 2페이즈로 한 번 전환 */
    const val BOSS_PHASE2_HP_RATIO = 0.5f
    const val BOSS_PHASE2_SPEED_MULT = 1.2f
    /** 2페이즈 전환 순간 깜빡이는 시간과 깜빡임 주기 */
    const val BOSS_PHASE2_FLASH_TIME = 0.5f
    const val BOSS_BLINK_INTERVAL = 0.08f

    /** 돌진: 예고선(length×width)을 보이며 정지 → length 만큼 speed 로 돌진. 돌진 중 접촉 피해 = damage */
    class DashSpec(
        val telegraphTime: Float, val length: Float, val width: Float, val speed: Float, val damage: Float,
        val repeat: Int, val repeatTelegraphTime: Float,
    )

    /** 원형 탄막: chargeTime 발광 → directions 방향 탄을 waveInterval 간격으로 waves 회, 회차마다 rotateDeg 회전 */
    class BarrageSpec(
        val chargeTime: Float, val directions: Int, val waves: Int, val waveInterval: Float, val rotateDeg: Float,
        val bulletSpeed: Float, val bulletLifetime: Float, val damage: Float,
    )

    /** 조준 연사: chargeTime 발광 + 조준선 → interval 간격으로 shots 발, 매 발 플레이어를 다시 조준 */
    class StreamSpec(
        val chargeTime: Float, val shots: Int, val interval: Float, val bulletSpeed: Float, val bulletLifetime: Float,
        val damage: Float,
    )

    /** 페이즈 하나의 수치. 패턴 사이에 chaseTime 초 동안 추적만 하고, 직전과 다른 패턴 하나를 무작위로 실행 */
    class BossPhase(val chaseTime: Float, val dash: DashSpec, val barrage: BarrageSpec, val stream: StreamSpec)

    val BOSS_PHASE1 = BossPhase(
        chaseTime = 2.0f,
        dash = DashSpec(1.0f, 6.0f, 1.2f, 15.0f, 40f, repeat = 1, repeatTelegraphTime = 0f),
        barrage = BarrageSpec(0.5f, 16, 4, 0.5f, 11.25f, 2.2f, 6.0f, 15f),
        stream = StreamSpec(0.5f, 8, 0.15f, 3.5f, 4.0f, 12f),
    )
    val BOSS_PHASE2 = BossPhase(
        chaseTime = 1.0f,
        dash = DashSpec(1.0f, 6.0f, 1.2f, 15.0f, 40f, repeat = 2, repeatTelegraphTime = 0.6f),
        barrage = BarrageSpec(0.5f, 16, 6, 0.5f, 11.25f, 2.2f, 6.0f, 15f),
        stream = StreamSpec(0.5f, 12, 0.12f, 3.5f, 4.0f, 12f),
    )

    // ---- 스폰 (10.4) ----
    class SpawnPhase(
        val start: Float,
        val end: Float,
        val enemy: EnemySpec,
        /** 화면 내 최대 일반 적 */
        val maxAlive: Int,
        val interval: Float,
        val count: Int,
    )

    val SPAWN_PHASES = listOf(
        SpawnPhase(start = 0f, end = 120f, enemy = ENEMY_A, maxAlive = 20, interval = 1.0f, count = 3),
        SpawnPhase(start = 120f, end = 240f, enemy = ENEMY_B, maxAlive = 40, interval = 1.0f, count = 4),
        SpawnPhase(start = 240f, end = 360f, enemy = ENEMY_C, maxAlive = 60, interval = 1.0f, count = 5),
        SpawnPhase(start = 360f, end = 480f, enemy = ENEMY_D, maxAlive = 80, interval = 0.8f, count = 6),
    )
    /** 생성 위치: 카메라 화면 경계에서 이만큼 바깥 */
    const val SPAWN_MARGIN = 1.0f

    // ---- 무기: 단검 (8.2) ----
    class DaggerLevel(val damage: Float, val cooldown: Float, val count: Int, val pierce: Int)

    const val DAGGER_KNOCKBACK = 0.2f
    const val DAGGER_SPEED = 8.0f
    const val DAGGER_LIFETIME = 1.5f
    const val DAGGER_HIT_RADIUS = 0.15f
    const val DAGGER_SPREAD_DEG = 10f
    val DAGGER_LEVELS = listOf(
        DaggerLevel(damage = 10f, cooldown = 1.0f, count = 1, pierce = 1),
        DaggerLevel(damage = 10f, cooldown = 1.0f, count = 2, pierce = 1),
        DaggerLevel(damage = 15f, cooldown = 1.0f, count = 2, pierce = 1),
        DaggerLevel(damage = 15f, cooldown = 1.0f, count = 3, pierce = 1),
        DaggerLevel(damage = 20f, cooldown = 1.0f, count = 3, pierce = 1),
    )

    // ---- 무기: 베기 (8.2) ----
    class SlashLevel(val damage: Float, val cooldown: Float, val radius: Float)

    const val SLASH_KNOCKBACK = 0.3f
    /** 기준점: 캡릭터 중심에서 조준 방향으로 이만큼 */
    const val SLASH_OFFSET = 0.3f
    const val SLASH_ARC_DEG = 90f
    /** 베는 그림이 보이는 시간 */
    const val SLASH_EFFECT_TIME = 0.15f
    val SLASH_LEVELS = listOf(
        SlashLevel(damage = 20f, cooldown = 1.5f, radius = 1.2f),
        SlashLevel(damage = 30f, cooldown = 1.5f, radius = 1.2f),
        SlashLevel(damage = 30f, cooldown = 1.5f, radius = 1.44f),
        SlashLevel(damage = 40f, cooldown = 1.5f, radius = 1.44f),
        SlashLevel(damage = 40f, cooldown = 1.5f, radius = 1.68f),
    )

    // ---- 무기: 오라 (8.2) ----
    class AuraLevel(val damage: Float, val tick: Float, val radius: Float)

    const val AURA_KNOCKBACK = 0f
    val AURA_LEVELS = listOf(
        AuraLevel(damage = 5f, tick = 0.5f, radius = 0.8f),
        AuraLevel(damage = 5f, tick = 0.5f, radius = 0.95f),
        AuraLevel(damage = 8f, tick = 0.5f, radius = 0.95f),
        AuraLevel(damage = 8f, tick = 0.5f, radius = 1.1f),
        AuraLevel(damage = 11f, tick = 0.5f, radius = 1.1f),
    )

    // ---- 무기: 유도 구슬 (8.2) ----
    class OrbLevel(val damage: Float, val cooldown: Float, val count: Int)

    const val ORB_KNOCKBACK = 0.2f
    const val ORB_SPEED = 6.0f
    const val ORB_TURN_RATE_DEG = 360f
    const val ORB_LIFETIME = 3.0f
    const val ORB_HIT_RADIUS = 0.18f
    val ORB_LEVELS = listOf(
        OrbLevel(damage = 12f, cooldown = 1.2f, count = 1),
        OrbLevel(damage = 12f, cooldown = 1.2f, count = 2),
        OrbLevel(damage = 12f, cooldown = 1.05f, count = 2),
        OrbLevel(damage = 12f, cooldown = 1.05f, count = 3),
        OrbLevel(damage = 12f, cooldown = 0.9f, count = 3),
    )

    // ---- 패시브 (8.3) ----
    enum class PassiveStat { Attack, ProjectileSpeed, Area, Cooldown }

    /** [perLevel] 0.10 = 10%. 레벨에 비례해 더해진다 */
    class PassiveSpec(val stat: PassiveStat, val perLevel: Float, val maxLevel: Int)

    val PASSIVE_MIGHT = PassiveSpec(PassiveStat.Attack, perLevel = 0.10f, maxLevel = 5)
    val PASSIVE_SWIFTNESS = PassiveSpec(PassiveStat.ProjectileSpeed, perLevel = 0.10f, maxLevel = 5)
    val PASSIVE_EXPANSION = PassiveSpec(PassiveStat.Area, perLevel = 0.10f, maxLevel = 5)
    val PASSIVE_HASTE = PassiveSpec(PassiveStat.Cooldown, perLevel = 0.08f, maxLevel = 5)

    // ---- 캐릭터 (7.5, 15장) ----
    const val ASSASSIN_COLOR = 0xFFFFFFFF
    const val WIZARD_COLOR = 0xFF8FD8FF

    // ---- 바닥 (10.6) ----
    const val FLOOR_COLOR = 0xFF2E3A32
    const val GRID_COLOR = 0x1FFFFFFF
    const val EDGE_COLOR = 0xFF1C241F
    const val GRID_SPACING = 2f
    const val EDGE_WIDTH = 1f

    // ---- 코루틴 (5장) ----
    /** 카운트다운 시작 숫자 (3 → 2 → 1) */
    const val COUNTDOWN_FROM = 3
    const val COUNTDOWN_STEP_MS = 1000L

    // ---- UI (2장) ----
    /** 누르는 것의 최소 크기 (dp) */
    const val MIN_TOUCH_DP = 48f
}
