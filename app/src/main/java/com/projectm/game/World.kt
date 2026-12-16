package com.projectm.game

import com.projectm.config.GameConfig
import com.projectm.game.entities.Boss
import com.projectm.game.entities.Enemy
import com.projectm.game.entities.EnemyBullet
import com.projectm.game.entities.Pickup
import com.projectm.game.entities.Player
import com.projectm.game.entities.Projectile
import com.projectm.game.progression.Experience
import com.projectm.game.progression.Chest
import com.projectm.game.progression.Inventory
import com.projectm.game.progression.LevelUp
import com.projectm.game.progression.LevelUpChoice
import com.projectm.game.progression.PlayerStats
import com.projectm.game.weapons.WeaponId
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * 한 판의 게임 세계 (명세서 4.2). Compose 상태가 아닌 일반 Kotlin 객체이고, 게임 루프만 [update] 로 고친다.
 * libGDX판 GameWorld 를 옮기는 중 (C2). 일반 적은 SimplePool 로 재사용한다.
 */
class World(val character: CharacterId) {

    /** 입력 (TouchLayer 가 쓰고 게임 루프가 읽는다, 명세서 13장) */
    class Input {
        /** 이동 방향 단위 벡터. 멈춤이면 0 */
        val move = Vec2()
        /** 회피 버튼이 눌렸음. 게임 루프가 다음 프레임에 처리하고 지운다 */
        @Volatile var dodgeRequested = false
    }

    /** 맞았을 때 부르는 콜백 (진동, 7.4). GameScreen 이 설정한다 */
    fun interface HitListener {
        fun onPlayerHit()
    }

    /** 보물상자를 열어 보상을 적용할 때마다 부른다 (화면 위 알림, 8.5). GameViewModel 이 설정한다 */
    fun interface ChestListener {
        fun onChestReward(reward: LevelUpChoice)
    }

    var chestListener: ChestListener? = null

    val input = Input()
    val camera = Camera()
    /** 판마다 새 시드 */
    val random = Random(System.nanoTime())

    val mapWidth = GameConfig.MAP_WIDTH
    val mapHeight = GameConfig.MAP_HEIGHT
    private val halfMapW = mapWidth / 2f
    private val halfMapH = mapHeight / 2f

    val stats = PlayerStats()
    /** 플레이어 (원점 = 맵 가운데) */
    val player = Player(character, stats)

    var hitListener: HitListener? = null

    /** 보유 무기. 시작 무기는 캐릭터마다 다르다 (7.5): 암살자 = 단검, 마법사 = 유도 구슬 */
    val inventory = Inventory().also {
        it.addWeapon(if (character == CharacterId.Assassin) WeaponId.Dagger else WeaponId.HomingOrb)
        stats.recalculate(it)
    }

    val experience = Experience()

    /** 아직 처리하지 않은 레벨업 횟수. 한 번에 여러 레벨이 오를 수 있다 (9.2) */
    var pendingLevelUps = 0
        private set

    // ---- 최종 보스 (8장) ----
    /** 등장한 보스. 죽은 뒤에도 참조는 남는다 (HUD 가 alive 로 구분) */
    var boss: Boss? = null
        private set
    private var bossAppearTime = 0f
    private var bossDefeated = false
    val enemyBullets = ArrayList<EnemyBullet>(INITIAL_BULLETS)
    private val bulletPool = SimplePool(INITIAL_BULLETS) { EnemyBullet() }

    /** 보스 등장 후 남은 제한 시간 (초). 보스가 없거나 죽었으면 0 */
    val bossTimeLeft: Float
        get() {
            val b = boss ?: return 0f
            if (!b.alive) return 0f
            return (GameConfig.BOSS_TIME_LIMIT - (time - bossAppearTime)).coerceAtLeast(0f)
        }

    /** 맵 위 드롭. 순서를 유지한다 (오래된 젬부터 합치기 위해) */
    val pickups = ArrayList<Pickup>(INITIAL_PICKUPS)
    private val pickupPool = SimplePool(INITIAL_PICKUPS) { Pickup() }
    private var expGemCount = 0

    /** 날아다니는 플레이어 투사체. 풀로 재사용한다 */
    val projectiles = ArrayList<Projectile>(INITIAL_PROJECTILES)
    private val projectilePool = SimplePool(INITIAL_PROJECTILES) { Projectile() }

    /** 처치 수 (결과 패널, 14.2). 무기 커밋에서 올린다 */
    var kills = 0
        private set

    /** 승패 판정 (3.2) */
    val rules = Rules()

    /** 게임 시간 (초). Playing 일 때만 흐른다 */
    var time = 0f
        private set

    // ---- 적 (10.2) ----
    /** 살아 있는 적 (그리기·충돌용). 그리기 순서를 위해 y 큰 순서로 정렬해 둔다 */
    val enemies = ArrayList<Enemy>(INITIAL_ENEMIES)
    private var normalAlive = 0
    /** 다음에 나올 정예의 번호 (GameConfig.ELITE_SPAWNS) */
    private var nextElite = 0
    private val spawnPoint = Vec2()
    private val enemyPool = SimplePool(INITIAL_ENEMIES) { Enemy() }
    private var nextSerial = 1

    private val grid = SpatialGrid(-halfMapW, -halfMapH, mapWidth, mapHeight, GameConfig.GRID_CELL_SIZE)
    private val nearby = ArrayList<Enemy>(64)
    private val spawner = Spawner(random)
    private val spawnFn = Spawner.SpawnFn { spec, x, y -> spawnEnemy(spec, x, y) }

    fun update(dt: Float) {
        time += dt
        if (input.dodgeRequested) {
            input.dodgeRequested = false
            player.tryDodge(input.move)
        }
        player.update(dt, input.move, halfMapW, halfMapH)
        camera.follow(player.position, mapWidth, mapHeight)

        // 생성 → 적 이동 → 격자 다시 채우기 → 적끼리 밀어내기
        spawner.update(dt, time, camera, halfMapW, halfMapH, normalAlive, spawnFn)
        spawnDueElites()
        spawnBossIfDue()
        boss?.updateBoss(dt, this, halfMapW, halfMapH)
        for (i in enemies.indices) enemies[i].update(dt, player.position, halfMapW, halfMapH)
        rebuildGrid()
        separateEnemies(dt)
        applyContactDamage()
        updateEnemyBullets(dt)

        // 무기 발사 → 투사체 이동·명중 → 죽은 적 제거
        val weapons = inventory.weapons
        for (i in weapons.indices) weapons[i].update(dt, this)
        updateProjectiles(dt)
        removeDeadEnemies()
        updatePickups(dt)

        sortEnemiesForDraw()

        // 프레임 끝에서 한 번만 승패 판정 (3.2). 승리 = 보스 처치, 패배 = 체력 0 또는 보스 제한 시간 초과
        val bossTimeUp = boss?.alive == true && time - bossAppearTime >= GameConfig.BOSS_TIME_LIMIT
        rules.evaluate(victory = bossDefeated, defeat = player.isDead || bossTimeUp)
    }

    /**
     * 적과 닿으면 접촉 피해 (7.4). 격자로 플레이어 주변 적만 본다.
     * 무적이면 Player.takeDamage 가 무시하므로 한 프레임에 한 번만 맞는다.
     */
    private fun applyContactDamage() {
        if (player.isInvincible || player.isDead) return
        val p = player.position
        grid.query(p.x, p.y, player.radius + maxEnemyRadius(), nearby)
        for (i in nearby.indices) {
            val e = nearby[i]
            if (!e.alive) continue
            val dx = e.position.x - p.x
            val dy = e.position.y - p.y
            val r = e.radius + player.radius
            if (dx * dx + dy * dy > r * r) continue
            if (player.takeDamage(e.currentContactDamage)) {
                hitListener?.onPlayerHit()
                return
            }
        }
    }


    private fun spawnEnemy(spec: GameConfig.EnemySpec, x: Float, y: Float) {
        val enemy = enemyPool.obtain()
        enemy.init(spec, x, y, nextSerial++, GameConfig.KNOCKBACK_RESIST_NORMAL)
        enemies.add(enemy)
        normalAlive++
    }

    /** 보스 등장 시각이 되면 화면 밖에서 한 번 내보낸다 (8.1) */
    private fun spawnBossIfDue() {
        if (time >= GameConfig.BOSS_APPEAR_TIME) spawnBoss()
    }

    /** 보스를 화면 밖에서 내보낸다. 이미 나왔으면 아무것도 하지 않는다 */
    private fun spawnBoss() {
        if (boss != null) return
        if (!spawner.pickSpawnPoint(camera, halfMapW, halfMapH, GameConfig.BOSS.radius, spawnPoint)) return
        val b = Boss(random)
        b.initBoss(spawnPoint.x, spawnPoint.y, nextSerial++)
        enemies.add(b)
        boss = b
        bossAppearTime = time
    }

    /** 테스트 패널: 보스 즉시 소환 (14.4, 디버그 빌드 전용) */
    fun devSummonBoss() = spawnBoss()

    /** 테스트 패널: 게임 시간 +[seconds]초 (14.4, 디버그 빌드 전용). 스폰 구간·정예·보스 시각이 따라서 앞당겨진다 */
    fun devAddTime(seconds: Float) {
        time += seconds
    }

    fun fireEnemyBullet(
        x: Float, y: Float, dirX: Float, dirY: Float,
        speed: Float, lifetime: Float, damage: Float, radius: Float,
    ) {
        val b = bulletPool.obtain()
        b.init(x, y, dirX, dirY, speed, lifetime, damage, radius)
        enemyBullets.add(b)
    }

    /** 보스 탄 이동 → 플레이어와 충돌 → 끝난 탄은 풀에 반환. 무적(회피) 중에는 통과한다 (8장) */
    private fun updateEnemyBullets(dt: Float) {
        var i = enemyBullets.size - 1
        while (i >= 0) {
            val b = enemyBullets[i]
            b.update(dt)
            if (kotlin.math.abs(b.position.x) > halfMapW || kotlin.math.abs(b.position.y) > halfMapH) b.expire()
            if (!b.isDone) {
                val r = b.radius + player.radius
                if (b.position.dst2(player.position) <= r * r && player.takeDamage(b.damage)) {
                    hitListener?.onPlayerHit()
                    b.expire()
                }
            }
            if (b.isDone) {
                enemyBullets.removeAt(i)
                b.reset()
                bulletPool.free(b)
            }
            i--
        }
    }

    /** 정해진 시각이 된 정예를 화면 밖에서 내보낸다 (10.3). 일반 적 수에는 세지 않는다 */
    private fun spawnDueElites() {
        val list = GameConfig.ELITE_SPAWNS
        while (nextElite < list.size && time >= list[nextElite].time) {
            val spawn = list[nextElite++]
            if (!spawner.pickSpawnPoint(camera, halfMapW, halfMapH, spawn.enemy.radius, spawnPoint)) continue
            val enemy = enemyPool.obtain()
            enemy.init(
                spawn.enemy, spawnPoint.x, spawnPoint.y, nextSerial++,
                GameConfig.KNOCKBACK_RESIST_ELITE, isElite = true,
            )
            enemies.add(enemy)
        }
    }

    private fun rebuildGrid() {
        grid.clear()
        for (i in enemies.indices) grid.insert(enemies[i])
    }

    /** 적끼리 충돌 반경으로 약하게 밀어낸다. 거의 겹치지 않고 무리를 이룬다 (명세서 10.5) */
    private fun separateEnemies(dt: Float) {
        val strength = min(1f, GameConfig.ENEMY_SEPARATION_RATE * dt)
        if (strength <= 0f) return
        val searchRadius = maxEnemyRadius() * 2f
        for (i in enemies.indices) {
            val e = enemies[i]
            grid.query(e.position.x, e.position.y, searchRadius, nearby)
            var pushX = 0f
            var pushY = 0f
            for (j in nearby.indices) {
                val o = nearby[j]
                if (o === e) continue
                val dx = e.position.x - o.position.x
                val dy = e.position.y - o.position.y
                val minDist = e.radius + o.radius
                val d2 = dx * dx + dy * dy
                if (d2 >= minDist * minDist) continue
                if (d2 < 1e-8f) {
                    // 완전히 겹치면 번호로 정한 방향으로 살짝 민다
                    pushX += if (e.serial > o.serial) minDist * 0.5f else -minDist * 0.5f
                    continue
                }
                val d = sqrt(d2)
                val overlap = (minDist - d) * 0.5f // 양쪽이 반씩 비킨다
                pushX += dx / d * overlap
                pushY += dy / d * overlap
            }
            if (pushX != 0f || pushY != 0f) {
                e.position.x += pushX * strength
                e.position.y += pushY * strength
                e.clampToMap(halfMapW, halfMapH)
            }
        }
    }

    /** 화면 안에 있는 살아 있는 적을 [out] 에 담는다 (유도 구슬 타겟용) */
    fun enemiesOnScreen(out: ArrayList<Enemy>) {
        out.clear()
        for (i in enemies.indices) {
            val e = enemies[i]
            if (e.alive && e.position.x >= camera.left && e.position.x <= camera.right &&
                e.position.y >= camera.bottom && e.position.y <= camera.top
            ) out.add(e)
        }
    }

    /** [from] 에서 가장 가까운 살아 있는 적. 없으면 null */
    private fun nearestEnemy(from: Vec2): Enemy? {
        var best: Enemy? = null
        var bestD2 = Float.MAX_VALUE
        for (i in enemies.indices) {
            val e = enemies[i]
            if (!e.alive) continue
            val d2 = e.position.dst2(from)
            if (d2 < bestD2) {
                bestD2 = d2
                best = e
            }
        }
        return best
    }

    /**
     * 적에게 피해를 준다. ([dirX], [dirY])는 넉백 방향 단위 벡터, [knockback]은 무기 넉백 거리.
     * 죽으면 처치 수를 올린다. 목록에서 빼는 일은 프레임 끝의 [removeDeadEnemies] 가 한다.
     */
    fun hitEnemy(enemy: Enemy, damage: Float, dirX: Float, dirY: Float, knockback: Float) {
        if (enemy.takeHit(damage, dirX, dirY, knockback)) kills++
    }

    fun fireProjectile(
        style: Projectile.Style,
        x: Float, y: Float, dirX: Float, dirY: Float,
        speed: Float, lifetime: Float, damage: Float, maxHits: Int, knockback: Float, hitRadius: Float,
    ): Projectile {
        val p = projectilePool.obtain()
        p.init(style, x, y, dirX, dirY, speed, lifetime, damage, maxHits, knockback, hitRadius)
        projectiles.add(p)
        return p
    }

    /** 투사체 이동 → 주변 적(격자)과 충돌 → 끝난 것은 풀에 반환 (명세서 8장, 10.5) */
    private fun updateProjectiles(dt: Float) {
        var i = projectiles.size - 1
        while (i >= 0) {
            val p = projectiles[i]
            // 유도 대상이 죽었으면 가장 가까운 적으로 다시 지정
            if (p.isHoming && !p.hasValidTarget) p.setTarget(nearestEnemy(p.position))
            p.update(dt)
            if (kotlin.math.abs(p.position.x) > halfMapW + PROJECTILE_MAP_MARGIN ||
                kotlin.math.abs(p.position.y) > halfMapH + PROJECTILE_MAP_MARGIN
            ) p.expire()

            if (!p.isDone) {
                grid.query(p.position.x, p.position.y, p.hitRadius + maxEnemyRadius(), nearby)
                for (j in nearby.indices) {
                    val e = nearby[j]
                    if (!e.alive || p.hasHit(e)) continue
                    val r = p.hitRadius + e.radius
                    if (e.position.dst2(p.position) > r * r) continue
                    // 넉백 방향 = 투사체 진행 방향 (7.5)
                    hitEnemy(e, p.damage, p.direction.x, p.direction.y, p.knockback)
                    p.recordHit(e)
                    if (p.isDone) break
                }
            }
            if (p.isDone) {
                projectiles.removeAt(i)
                p.reset()
                projectilePool.free(p)
            }
            i--
        }
    }

    private val levelUp = LevelUp(random)
    private val chest = Chest(random)

    /** 레벨업 카드 후보 (레벨업 패널을 열 때, 카드 묶음마다 한 번) */
    fun rollLevelUp(): List<LevelUpChoice> = levelUp.roll(inventory)

    /** 고른 카드를 적용하고 대기 중인 레벨업을 하나 줄인다 (9.2) */
    fun applyLevelUp(choice: LevelUpChoice) {
        applyChoice(choice)
        if (pendingLevelUps > 0) pendingLevelUps--
    }

    /** 보물상자: 게임을 멈추지 않고 보상을 바로 적용하고 알림을 띄운다 (8.5) */
    private fun openChest() {
        val reward = chest.roll(inventory)
        applyChoice(reward)
        chestListener?.onChestReward(reward)
    }

    private fun applyChoice(choice: LevelUpChoice) {
        when (choice.kind) {
            LevelUpChoice.Kind.WeaponUp -> choice.weapon?.let { inventory.levelUpWeapon(it) }
            LevelUpChoice.Kind.NewWeapon -> choice.weapon?.let { inventory.addWeapon(it) }
            LevelUpChoice.Kind.PassiveUp -> choice.passive?.let { inventory.levelUpPassive(it) }
            LevelUpChoice.Kind.NewPassive -> choice.passive?.let { inventory.addPassive(it) }
            LevelUpChoice.Kind.Heal -> player.heal(stats.maxHp * GameConfig.LEVEL_UP_FALLBACK_HEAL_RATIO)
        }
        stats.recalculate(inventory)
    }

    private fun dropPickup(kind: Pickup.Kind, x: Float, y: Float, value: Int) {
        val p = pickupPool.obtain()
        p.init(kind, x, y, value)
        pickups.add(p)
        if (kind == Pickup.Kind.Exp) expGemCount++
    }

    /** 맵 위 경험치 젬이 MAX_GEMS 를 넘으면 가장 오래된 젬들을 하나로 합친다 (9.1) */
    private fun mergeOldGems() {
        var toMerge = expGemCount - GameConfig.MAX_GEMS
        if (toMerge <= 0) return
        var target: Pickup? = null
        var i = 0
        while (i < pickups.size && toMerge > 0) {
            val p = pickups[i]
            // 끌려오는 중인 젬은 곧 획득되므로 건드리지 않는다
            if (p.kind != Pickup.Kind.Exp || p.attracted) {
                i++
                continue
            }
            if (target == null) {
                target = p
                i++
            } else {
                target.value += p.value
                pickups.removeAt(i)
                p.reset()
                pickupPool.free(p)
                expGemCount--
                toMerge--
            }
        }
    }

    /** 획득 범위 안이면 끌려오기 시작하고, 닿으면 획득한다 (9.1) */
    private fun updatePickups(dt: Float) {
        val range = stats.pickupRange
        val range2 = range * range
        val p0 = player.position
        var i = pickups.size - 1
        while (i >= 0) {
            val p = pickups[i]
            val collected = if (p.canBeAttracted) {
                if (!p.attracted && p.position.dst2(p0) <= range2) p.attract()
                p.attracted && p.pullToward(p0, GameConfig.PICKUP_PULL_SPEED, dt, player.radius)
            } else {
                // 보물상자: 직접 닿아야 획득
                val reach = player.radius + p.touchRadius
                p.position.dst2(p0) <= reach * reach
            }
            if (collected) {
                collect(p)
                pickups.removeAt(i)
                p.reset()
                pickupPool.free(p)
            }
            i--
        }
    }

    private fun collect(p: Pickup) {
        when (p.kind) {
            Pickup.Kind.Exp -> {
                expGemCount--
                pendingLevelUps += experience.add(p.value)
            }
            Pickup.Kind.Heal -> player.heal(stats.maxHp * GameConfig.HEAL_ITEM_RATIO)
            Pickup.Kind.Chest -> openChest()
        }
    }

    /**
     * 죽은 적을 목록에서 빼고 풀에 돌려준다.
     * 경험치 젬은 확정 드롭, 회복 아이템은 확률 (10.2).
     */
    private fun removeDeadEnemies() {
        var i = enemies.size - 1
        while (i >= 0) {
            val e = enemies[i]
            if (!e.alive) {
                val x = e.position.x
                val y = e.position.y
                if (e is Boss) {
                    // 보스 처치 = 승리. 드롭 없음, 풀에도 돌려주지 않는다 (8.1)
                    bossDefeated = true
                    enemies.removeAt(i)
                    i--
                    continue
                }
                if (e.exp > 0) dropPickup(Pickup.Kind.Exp, x, y, e.exp)
                if (e.isElite) {
                    // 정예: 회복 아이템 확정 (10.3)
                    dropPickup(Pickup.Kind.Heal, x + DROP_SPREAD, y, 0)
                    dropPickup(Pickup.Kind.Chest, x, y + DROP_SPREAD, 0)
                } else if (random.nextFloat() < GameConfig.NORMAL_HEAL_CHANCE) {
                    dropPickup(Pickup.Kind.Heal, x - DROP_SPREAD, y, 0)
                }
                enemies.removeAt(i)
                if (!e.isElite) normalAlive--
                e.reset()
                enemyPool.free(e)
            }
            i--
        }
        mergeOldGems()
    }

    /** 무기 판정 범위에 더하는 적 반경 최댓값 */
    fun maxEnemyRadius(): Float = MAX_NORMAL_RADIUS

    /** (x, y) 에서 [radius] 안에 있을 수 있는 적을 [out] 에 담는다 (격자 칸 단위, 거리는 호출 쪽이 확인) */
    fun queryEnemies(x: Float, y: Float, radius: Float, out: ArrayList<Enemy>) {
        grid.query(x, y, radius, out)
    }

    /**
     * 적끼리 겹칠 때 아래쪽(y가 작은) 적이 앞에 보이게 y 큰 순서로 정렬한다 (명세서 15장).
     * 삽입 정렬: 이전 프레임에 이미 거의 정렬돼 있어 빠르고, 새 객체를 만들지 않는다.
     */
    private fun sortEnemiesForDraw() {
        for (i in 1 until enemies.size) {
            val e = enemies[i]
            val y = e.position.y
            var j = i - 1
            while (j >= 0 && enemies[j].position.y < y) {
                enemies[j + 1] = enemies[j]
                j--
            }
            enemies[j + 1] = e
        }
    }

    private companion object {
        const val INITIAL_ENEMIES = 128
        const val INITIAL_PROJECTILES = 64
        const val INITIAL_PICKUPS = 160
        const val INITIAL_BULLETS = 128
        /** 한 번에 두 가지가 떨어질 때 겹치지 않게 띄우는 거리 (u) */
        const val DROP_SPREAD = 0.2f
        /** 투사체가 맵 밖으로 이만큼 나가면 사라진다 (u) */
        const val PROJECTILE_MAP_MARGIN = 1f
        /** 일반 적 A~D·정예 중 가장 큰 충돌 반경 */
        val MAX_NORMAL_RADIUS = maxOf(
            GameConfig.ENEMY_A.radius, GameConfig.ENEMY_B.radius, GameConfig.ENEMY_C.radius, GameConfig.ENEMY_D.radius,
            GameConfig.ELITE_RADIUS, GameConfig.BOSS.radius,
        )
    }
}
