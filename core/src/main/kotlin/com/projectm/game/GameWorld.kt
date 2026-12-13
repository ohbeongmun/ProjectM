package com.projectm.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.RandomXS128
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.Array
import com.badlogic.gdx.utils.Pool
import com.projectm.ProjectMGame
import com.projectm.audio.MusicId
import com.projectm.audio.SoundId
import com.projectm.data.BalanceData
import com.projectm.data.EliteData
import com.projectm.data.EnemyData
import com.projectm.entities.Boss
import com.projectm.entities.Burst
import com.projectm.entities.Elite
import com.projectm.entities.Enemy
import com.projectm.entities.EnemyBullet
import com.projectm.entities.Pickup
import com.projectm.entities.Player
import com.projectm.entities.Projectile
import com.projectm.map.MapBuilder
import com.projectm.map.MapRenderer
import com.projectm.map.TileMap
import com.projectm.patterns.Pattern
import com.projectm.progression.Chest
import com.projectm.progression.Experience
import com.projectm.progression.Inventory
import com.projectm.progression.LevelUp
import com.projectm.progression.LevelUpChoice
import com.projectm.progression.PlayerStats
import com.projectm.telegraph.GroundTelegraph
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * 한 판의 게임 세계: 맵, 플레이어, 적·정예, 투사체, 적 탄, 장판, 드롭, 무기·성장, 생성, 충돌.
 * 업데이트 순서는 [update] 참고. 일반 적·투사체·탄·장판·드롭은 Pool 로 재사용한다.
 */
class GameWorld(game: ProjectMGame, character: BalanceData.Character) {

    private val balance = game.balance
    private val enemyData = game.enemyData
    private val eliteData = game.eliteData
    private val bossData = game.bossData
    private val settings = game.settings
    private val audio = game.audio
    /** 판마다 새 시드. 패턴도 같이 쓴다 */
    val random = RandomXS128()

    val map: TileMap = MapBuilder.build(balance.mapWidth, balance.mapHeight)
    private val mapRenderer = MapRenderer(game.mapData)

    // 성장 (명세서 5·6장)
    val inventory = Inventory(balance.slots, game.weaponData, game.passiveData)
    /** 영구 강화는 판 시작 때의 단계로 정해진다 (명세서 10.2) */
    val stats = PlayerStats(balance, game.passiveData, game.upgrades.bonuses())
    val experience = Experience(balance.experience)
    private val levelUp = LevelUp(balance.levelUpWeights, random)
    private val chest = Chest(random)

    /** 아직 처리하지 않은 레벨업 수. 한 번에 여러 레벨이 오르면 패널을 그 횟수만큼 연속 표시 */
    var pendingLevelUps = 0
        private set
    /** 보물상자를 열어 보상을 적용할 때마다 불린다 (화면 위 알림용, 5.5) */
    var onChestReward: ((LevelUpChoice) -> Unit)? = null

    val player: Player
    val timer = GameTimer()
    val run = RunState()

    // 최종 보스 (명세서 8장). 보스전은 별도 상태가 아니라 Playing 중 표시로 처리 (3.1)
    var isBossFight = false
        private set
    /** 살아 있는 보스. 없으면 null */
    var boss: Boss? = null
        private set
    /** 보스를 처치했으면 true (승리 신호) */
    var bossDefeated = false
        private set
    private val bossBody = Boss(bossData, random, game.spawnData.phases.last().enemy)
    private var bossStartTime = 0f

    /** 보스 제한 시간 남은 초 (HUD) */
    val bossTimeLeft: Float
        get() = if (!isBossFight) 0f else max(0f, balance.bossTiming.timeLimit - (timer.elapsed - bossStartTime))

    /** 보스 등장 후 제한 시간을 넘었으면 true (패배 신호) */
    val bossTimeUp: Boolean
        get() = isBossFight && !bossDefeated && timer.elapsed - bossStartTime >= balance.bossTiming.timeLimit

    /** 일반 적과 정예 모두 (충돌·무기 판정용) */
    val enemies = Array<Enemy>(false, INITIAL_ENEMIES)
    private val elites = Array<Elite>(false, MAX_ELITES)
    private var normalAlive = 0
    private val projectiles = Array<Projectile>(false, INITIAL_PROJECTILES)
    private val enemyBullets = Array<EnemyBullet>(false, INITIAL_BULLETS)
    /** 화면에 있는 적 탄 수 (테스트 영역 FPS 표시용) */
    val enemyBulletCount: Int get() = enemyBullets.size
    private val groundTelegraphs = Array<GroundTelegraph>(false, 16)
    private val bursts = Array<Burst>(false, 32)
    /** 순서 유지 (오래된 젬부터 합치기 위해) */
    private val pickups = Array<Pickup>(true, INITIAL_PICKUPS)
    private var expGemCount = 0

    private val enemyPool = object : Pool<Enemy>(INITIAL_ENEMIES) {
        override fun newObject() = Enemy()
    }
    private val projectilePool = object : Pool<Projectile>(INITIAL_PROJECTILES) {
        override fun newObject() = Projectile()
    }
    private val bulletPool = object : Pool<EnemyBullet>(INITIAL_BULLETS) {
        override fun newObject() = EnemyBullet()
    }
    private val groundPool = object : Pool<GroundTelegraph>(16) {
        override fun newObject() = GroundTelegraph()
    }
    private val burstPool = object : Pool<Burst>(32) {
        override fun newObject() = Burst()
    }
    private val pickupPool = object : Pool<Pickup>(INITIAL_PICKUPS) {
        override fun newObject() = Pickup()
    }
    private var nextSerial = 1

    private val grid = SpatialGrid(map.minX, map.minY, map.width.toFloat(), map.height.toFloat(), GRID_CELL)
    private val nearby = Array<Enemy>(false, 64)
    private val spawner = Spawner(game.spawnData, random, eliteData.radius)
    private val spawnEnemyFn: (EnemyData.EnemyType, Float, Float) -> Unit = ::spawnEnemy
    private val spawnEliteFn: (EliteData.EliteType, Float, Float) -> Unit = ::spawnElite

    /** 무기 판정 범위에 더하는 적 반경 최댓값 (정예·보스 포함) */
    val maxEnemyRadius: Float = max(max(enemyData.maxRadius, eliteData.radius), bossData.radius)

    /** 이번 프레임에 플레이어가 맞았는지 (진동용) */
    var playerHitThisFrame = false
        private set

    /** 화면 범위 (생성 위치·유도 구슬 대상·정예 패턴). GameScreen 이 매 프레임 넣는다 */
    private var viewLeft = 0f
    private var viewRight = 0f
    private var viewBottom = 0f
    private var viewTop = 0f

    init {
        // 시작 무기와 몸 색은 고른 캐릭터 (명세서 4.5)
        inventory.addWeapon(character.startWeapon)
        stats.recalculate(inventory)
        player = Player(balance, stats, character.color)
    }

    fun setView(camera: OrthographicCamera) {
        val halfW = camera.viewportWidth * camera.zoom / 2f
        val halfH = camera.viewportHeight * camera.zoom / 2f
        viewLeft = camera.position.x - halfW
        viewRight = camera.position.x + halfW
        viewBottom = camera.position.y - halfH
        viewTop = camera.position.y + halfH
    }

    fun update(dt: Float, moveInput: Vector2, dodgeRequested: Boolean) {
        playerHitThisFrame = false
        timer.update(dt)

        // 1. 플레이어
        if (dodgeRequested && player.tryDodge(moveInput)) audio.play(SoundId.Dodge)
        player.update(dt, moveInput, map)

        // 2. 생성 (일반 적·정예). 보스가 나오면 생성 종료 (7.4)
        if (!isBossFight) {
            spawner.update(
                dt, timer.elapsed, viewLeft, viewBottom, viewRight, viewTop,
                map, normalAlive, spawnEnemyFn, spawnEliteFn,
            )
            if (timer.elapsed >= balance.bossTiming.appearTime) startBossFight()
        }

        // 3. 정예·보스 패턴 → 적 이동 → 격자 다시 채우기 → 적끼리 밀어내기
        for (i in 0 until elites.size) {
            val e = elites[i]
            e.updatePattern(dt, this, isOnScreen(e.position.x, e.position.y))
        }
        boss?.updateBoss(dt, this)
        for (i in 0 until enemies.size) enemies[i].update(dt, player.position, map)
        rebuildGrid()
        separateEnemies(dt)

        // 4. 무기 발사 → 투사체 이동·명중 → 죽은 적 제거(드롭)
        val weapons = inventory.weapons
        for (i in 0 until weapons.size) weapons[i].update(dt, this)
        updateProjectiles(dt)
        removeDeadEnemies()

        // 5. 장판·적 탄 → 드롭 끌림·획득 → 접촉 피해
        updateGroundTelegraphs(dt)
        updateEnemyBullets(dt)
        updatePickups(dt)
        applyContactDamage()
        updateBursts(dt)
        if (playerHitThisFrame) {
            audio.play(SoundId.PlayerHit)
            if (settings.vibration) Gdx.input.vibrate(balance.hit.vibrateMs)
        }
    }

    // ---------------------------------------------------------------- 무기·패턴이 쓰는 함수

    /** (x, y) 주변 [radius] 안에 있을 수 있는 적 (실제 거리는 호출 쪽에서 확인) */
    fun queryEnemies(x: Float, y: Float, radius: Float, out: Array<Enemy>) = grid.query(x, y, radius, out)

    fun isOnScreen(x: Float, y: Float): Boolean = x >= viewLeft && x <= viewRight && y >= viewBottom && y <= viewTop

    /** 화면 안에 있는 살아 있는 적 */
    fun enemiesOnScreen(out: Array<Enemy>) {
        out.clear()
        for (i in 0 until enemies.size) {
            val e = enemies[i]
            if (e.alive && isOnScreen(e.position.x, e.position.y)) out.add(e)
        }
    }

    /** 적에게 피해를 준다. ([dirX], [dirY])는 넉백 방향 단위 벡터, [knockback]은 무기 넉백 거리 (저항은 적이 반영) */
    fun hitEnemy(enemy: Enemy, damage: Float, dirX: Float, dirY: Float, knockback: Float) {
        if (enemy.takeHit(damage, dirX, dirY, knockback, balance.knockback.stunTime)) {
            run.kills++
            audio.play(SoundId.EnemyDie) // 한 프레임에 여러 마리여도 한 번만 재생됨
        }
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

    /** 정예·보스 탄 */
    fun fireEnemyBullet(
        x: Float, y: Float, dirX: Float, dirY: Float,
        speed: Float, lifetime: Float, damage: Float, radius: Float,
    ) {
        val b = bulletPool.obtain()
        b.init(x, y, dirX, dirY, speed, lifetime, damage, radius)
        enemyBullets.add(b)
    }

    /** 낙하 장판 예고. 예고가 차오르면 폭발한다 (명세서 9장) */
    fun spawnGroundTelegraph(x: Float, y: Float, radius: Float, telegraphTime: Float, activeTime: Float, damage: Float) {
        val g = groundPool.obtain()
        g.init(x, y, radius, telegraphTime, activeTime, damage)
        groundTelegraphs.add(g)
    }

    // ---------------------------------------------------------------- 레벨업·상자

    /** 레벨업 카드 후보 (레벨업 패널을 열 때 한 번) */
    fun rollLevelUp(): List<LevelUpChoice> = levelUp.roll(inventory)

    /** 고른 카드를 적용하고 대기 중인 레벨업을 하나 줄인다. */
    fun applyLevelUp(choice: LevelUpChoice) {
        applyChoice(choice, balance.levelUpFallback.souls)
        if (pendingLevelUps > 0) pendingLevelUps--
    }

    /** 보물상자: 게임을 멈추지 않고 보상을 바로 적용한다 (명세서 5.5). */
    private fun openChest() {
        val reward = chest.roll(inventory)
        applyChoice(reward, balance.chest.fallbackSouls)
        onChestReward?.invoke(reward)
    }

    private fun applyChoice(choice: LevelUpChoice, souls: Int) {
        when (choice.kind) {
            LevelUpChoice.Kind.Evolve -> choice.weapon?.let {
                inventory.evolve(it)
                audio.play(SoundId.Evolve)
            }
            LevelUpChoice.Kind.WeaponUp -> choice.weapon?.let { inventory.levelUpWeapon(it) }
            LevelUpChoice.Kind.PassiveUp -> choice.passive?.let { inventory.levelUpPassive(it) }
            LevelUpChoice.Kind.NewWeapon -> choice.weapon?.let { inventory.addWeapon(it) }
            LevelUpChoice.Kind.NewPassive -> choice.passive?.let { inventory.addPassive(it) }
            LevelUpChoice.Kind.Heal -> player.heal(stats.maxHp * balance.levelUpFallback.healRatio)
            LevelUpChoice.Kind.Souls -> run.souls += souls
        }
        stats.recalculate(inventory)
    }

    /** 테스트 영역·PC 개발 키 B: 보스 즉시 소환 (명세서 11.4) */
    fun devSummonBoss() {
        if (!isBossFight) startBossFight()
    }

    /**
     * 보스 등장 (명세서 8.1).
     * - 맵의 일반·정예 적 전부 제거 (드롭 없음)
     * - 남은 경험치 젬·소울·회복 아이템을 거리와 관계없이 전부 플레이어에게 끌어와 획득
     * - 화면 바깥 위쪽에 보스 생성
     */
    private fun startBossFight() {
        isBossFight = true
        bossStartTime = timer.elapsed
        audio.play(SoundId.BossAppear)
        audio.playMusic(MusicId.Boss)

        for (i in 0 until enemies.size) {
            val e = enemies[i]
            if (e is Elite) e.stopPattern() else enemyPool.free(e)
        }
        enemies.clear()
        elites.clear()
        normalAlive = 0

        for (i in 0 until pickups.size) {
            val p = pickups[i]
            if (p.canBeAttracted) p.attract()
        }

        val point = Vector2()
        spawner.bossSpawnPoint(viewLeft, viewBottom, viewRight, viewTop, map, bossData.radius, point)
        bossBody.initBoss(point.x, point.y, nextSerial++)
        boss = bossBody
        enemies.add(bossBody)
    }

    /** PC 개발 키 L: 레벨 +1 (개발 편의, 테스트 영역에는 없음) */
    fun devGrantLevel() {
        pendingLevelUps += experience.add(experience.required - experience.exp)
    }

    // ---------------------------------------------------------------- 내부

    private fun spawnEnemy(type: EnemyData.EnemyType, x: Float, y: Float) {
        val enemy = enemyPool.obtain()
        enemy.init(type, x, y, nextSerial++, balance.knockback.resistNormal)
        enemies.add(enemy)
        normalAlive++
    }

    private fun spawnElite(type: EliteData.EliteType, x: Float, y: Float) {
        // 한 판 최대 7마리라 새로 만든다
        val pattern = Pattern.create(type.pattern, eliteData.bulletLifetime, eliteData.bulletRadius)
        val elite = Elite(type, pattern)
        elite.initElite(x, y, nextSerial++, eliteData.radius, balance.knockback.resistElite)
        enemies.add(elite)
        elites.add(elite)
    }

    private fun rebuildGrid() {
        grid.clear()
        for (i in 0 until enemies.size) grid.insert(enemies[i])
    }

    /** 적끼리 충돌 반경으로 약하게 밀어낸다. 거의 겹치지 않고 무리를 이룬다 (명세서 7.5). */
    private fun separateEnemies(dt: Float) {
        val strength = min(1f, balance.enemySeparationRate * dt)
        if (strength <= 0f) return
        val searchRadius = maxEnemyRadius * 2f
        for (i in 0 until enemies.size) {
            val e = enemies[i]
            grid.query(e.position.x, e.position.y, searchRadius, nearby)
            var pushX = 0f
            var pushY = 0f
            for (j in 0 until nearby.size) {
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
                e.clampToMap(map)
            }
        }
    }

    private fun updateProjectiles(dt: Float) {
        var i = projectiles.size - 1
        while (i >= 0) {
            val p = projectiles[i]
            // 유도 대상이 죽었으면 가장 가까운 적으로 다시 지정
            if (p.isHoming && !p.hasValidTarget) p.setTarget(nearestEnemy(p.position))
            p.update(dt)
            if (isOutsideMap(p.position)) p.expire()
            if (!p.isDone) {
                grid.query(p.position.x, p.position.y, p.hitRadius + maxEnemyRadius, nearby)
                for (j in 0 until nearby.size) {
                    val e = nearby[j]
                    if (!e.alive || p.hasHit(e)) continue
                    val r = p.hitRadius + e.radius
                    if (e.position.dst2(p.position) > r * r) continue
                    // 넉백 방향 = 투사체 진행 방향 (명세서 7.5)
                    hitEnemy(e, p.damage, p.direction.x, p.direction.y, p.knockback)
                    p.recordHit(e)
                    if (p.explosionRadius > 0f) explode(p.position.x, p.position.y, p.explosionRadius, p.damage * p.explosionRatio, e)
                    if (p.isDone) break
                }
            }
            if (p.isDone) {
                projectiles.removeIndex(i)
                projectilePool.free(p)
            }
            i--
        }
    }

    /** 유성 구슬 폭발: 반경 안 적에게 피해 (직접 맞은 [except] 는 제외) */
    private fun explode(x: Float, y: Float, radius: Float, damage: Float, except: Enemy) {
        val burst = burstPool.obtain()
        burst.init(x, y, radius)
        bursts.add(burst)
        grid.query(x, y, radius + maxEnemyRadius, nearby)
        for (j in 0 until nearby.size) {
            val e = nearby[j]
            if (e === except || !e.alive) continue
            val r = radius + e.radius
            if (e.position.dst2(x, y) > r * r) continue
            hitEnemy(e, damage, 0f, 0f, 0f)
        }
    }

    private fun isOutsideMap(p: Vector2): Boolean =
        p.x < map.minX || p.x > map.maxX || p.y < map.minY || p.y > map.maxY

    private fun nearestEnemy(from: Vector2): Enemy? {
        var best: Enemy? = null
        var bestD2 = Float.MAX_VALUE
        for (i in 0 until enemies.size) {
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

    private fun removeDeadEnemies() {
        val drops = balance.drops
        var i = enemies.size - 1
        while (i >= 0) {
            val e = enemies[i]
            if (!e.alive) {
                val x = e.position.x
                val y = e.position.y
                // 경험치 젬(확정): 그 적의 경험치 전부 (명세서 6.1). 보스는 드롭 없음
                if (e !is Boss) dropPickup(Pickup.Kind.Exp, x, y, e.exp)
                enemies.removeIndex(i)
                if (e is Boss) {
                    // 보스 처치: 소울 지급 후 승리 (명세서 8.2). 드롭 없음
                    e.stopPattern()
                    boss = null
                    bossDefeated = true
                    run.souls += bossData.souls
                } else if (e is Elite) {
                    // 정예 확정 드롭: 보물상자, 소울, 회복 아이템 (명세서 7.3). 겹치지 않게 조금씩 떨어뜨림
                    e.stopPattern()
                    elites.removeValue(e, true)
                    dropPickup(Pickup.Kind.Chest, x, y + DROP_SPREAD, 0)
                    dropPickup(Pickup.Kind.Soul, x - DROP_SPREAD, y, drops.eliteSouls)
                    dropPickup(Pickup.Kind.Heal, x + DROP_SPREAD, y, 0)
                } else {
                    // 일반 적: 소울·회복 아이템은 확률 (명세서 7.2)
                    if (random.nextFloat() < drops.normalSoulChance) dropPickup(Pickup.Kind.Soul, x + DROP_SPREAD, y, drops.normalSouls)
                    if (random.nextFloat() < drops.normalHealChance) dropPickup(Pickup.Kind.Heal, x - DROP_SPREAD, y, 0)
                    normalAlive--
                    enemyPool.free(e)
                }
            }
            i--
        }
        mergeOldGems()
    }

    private fun dropPickup(kind: Pickup.Kind, x: Float, y: Float, value: Int) {
        if (kind == Pickup.Kind.Exp && value <= 0) return
        val p = pickupPool.obtain()
        p.init(kind, x, y, value)
        pickups.add(p)
        if (kind == Pickup.Kind.Exp) expGemCount++
    }

    /** 맵 위 경험치 젬이 maxGems 를 넘으면 가장 오래된 젬들을 하나로 합친다 (명세서 6.1). */
    private fun mergeOldGems() {
        val excess = expGemCount - balance.pickups.maxGems
        if (excess <= 0) return
        var target: Pickup? = null
        var toMerge = excess // target 에 합칠 개수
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
                pickups.removeIndex(i)
                pickupPool.free(p)
                expGemCount--
                toMerge--
            }
        }
    }

    private fun updateGroundTelegraphs(dt: Float) {
        var i = groundTelegraphs.size - 1
        while (i >= 0) {
            val g = groundTelegraphs[i]
            if (g.update(dt, player)) playerHitThisFrame = true
            if (g.isDone) {
                groundTelegraphs.removeIndex(i)
                groundPool.free(g)
            }
            i--
        }
    }

    private fun updateEnemyBullets(dt: Float) {
        var i = enemyBullets.size - 1
        while (i >= 0) {
            val b = enemyBullets[i]
            b.update(dt)
            // 맵 경계에 닿으면 소멸 (명세서 7.3)
            if (isOutsideMap(b.position)) b.expire()
            if (!b.isDone) {
                val r = b.radius + player.radius
                // 무적(회피) 중에는 통과한다
                if (b.position.dst2(player.position) <= r * r && player.takeDamage(b.damage)) {
                    playerHitThisFrame = true
                    b.expire()
                }
            }
            if (b.isDone) {
                enemyBullets.removeIndex(i)
                bulletPool.free(b)
            }
            i--
        }
    }

    private fun updatePickups(dt: Float) {
        val range = stats.pickupRange
        val range2 = range * range
        val pullSpeed = balance.pickups.pullSpeed
        var i = pickups.size - 1
        while (i >= 0) {
            val p = pickups[i]
            val collected = if (p.canBeAttracted) {
                if (!p.attracted && p.position.dst2(player.position) <= range2) p.attract()
                p.attracted && p.pullToward(player.position, pullSpeed, dt, player.radius)
            } else {
                // 보물상자: 직접 닿아야 획득
                val reach = player.radius + p.touchRadius
                p.position.dst2(player.position) <= reach * reach
            }
            if (collected) {
                collect(p)
                pickups.removeIndex(i)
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
                audio.play(SoundId.PickupExp)
            }
            Pickup.Kind.Soul -> {
                run.souls += p.value
                audio.play(SoundId.PickupSoul)
            }
            Pickup.Kind.Heal -> {
                player.heal(stats.maxHp * balance.drops.healRatio)
                audio.play(SoundId.PickupHeal)
            }
            Pickup.Kind.Chest -> {
                audio.play(SoundId.ChestOpen)
                openChest()
            }
        }
    }

    /** 적과 겹치면 접촉 피해. 서로 밀지는 않는다 (명세서 7.5). 돌진 중인 정예는 패턴 피해 */
    private fun applyContactDamage() {
        if (player.isInvincible) return
        grid.query(player.position.x, player.position.y, player.radius + maxEnemyRadius, nearby)
        for (j in 0 until nearby.size) {
            val e = nearby[j]
            if (!e.alive) continue
            val r = player.radius + e.radius
            if (e.position.dst2(player.position) > r * r) continue
            if (player.takeDamage(e.currentContactDamage)) {
                playerHitThisFrame = true
                break // 맞으면 1초 무적이라 더 볼 필요 없음
            }
        }
    }

    private fun updateBursts(dt: Float) {
        var i = bursts.size - 1
        while (i >= 0) {
            val b = bursts[i]
            b.update(dt)
            if (b.isDone) {
                bursts.removeIndex(i)
                burstPool.free(b)
            }
            i--
        }
    }

    /**
     * 그리는 순서 (명세서 7.6): 바닥 → 장판 예고 → 드롭 → 무기 바닥 효과 → 돌진·조준 예고선
     * → 적 → 플레이어 → 플레이어 투사체 → 적 탄 → 폭발 → 베기 효과. [shapes]는 Filled 모드.
     */
    fun draw(shapes: ShapeRenderer, camera: OrthographicCamera) {
        mapRenderer.draw(shapes, camera, map)
        for (i in 0 until groundTelegraphs.size) groundTelegraphs[i].draw(shapes)
        for (i in 0 until pickups.size) pickups[i].draw(shapes)
        val weapons = inventory.weapons
        for (i in 0 until weapons.size) weapons[i].drawUnder(shapes, this)
        for (i in 0 until elites.size) elites[i].drawTelegraph(shapes)
        boss?.drawTelegraph(shapes)
        sortEnemiesForDraw()
        for (i in 0 until enemies.size) enemies[i].draw(shapes)
        player.draw(shapes)
        for (i in 0 until projectiles.size) projectiles[i].draw(shapes)
        for (i in 0 until enemyBullets.size) enemyBullets[i].draw(shapes)
        for (i in 0 until bursts.size) bursts[i].draw(shapes)
        for (i in 0 until weapons.size) weapons[i].drawOver(shapes, this)
    }

    /**
     * 적끼리 겹칠 때 아래쪽(y가 작은) 적이 앞에 보이게 y 큰 순서로 그린다 (명세서 13장).
     * 삽입 정렬: 이전 프레임에 이미 거의 정렬돼 있어 빠르고, 새 객체를 만들지 않는다.
     */
    private fun sortEnemiesForDraw() {
        // enemies.items 는 실제로 Object[] 라 Enemy[] 로 쓰면 ClassCastException. get/set 사용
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
        /** 격자 칸 크기 (u). 적 지름(0.6u)보다 크게 */
        const val GRID_CELL = 1f
        const val INITIAL_ENEMIES = 128
        const val INITIAL_PROJECTILES = 64
        /** 보스 탄 풀 최소 120개 (명세서 8.3) */
        const val INITIAL_BULLETS = 128
        const val INITIAL_PICKUPS = 160
        const val MAX_ELITES = 8
        /** 정예 드롭이 겹치지 않게 띄우는 거리 (그림용) */
        const val DROP_SPREAD = 0.35f
    }
}
