package com.projectm.game

import com.projectm.config.GameConfig
import com.projectm.game.entities.Enemy
import com.projectm.game.entities.Player
import com.projectm.game.progression.PlayerStats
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

    val input = Input()
    val camera = Camera()
    /** 판마다 새 시드 */
    val random = Random(System.nanoTime())

    val mapWidth = GameConfig.MAP_WIDTH
    val mapHeight = GameConfig.MAP_HEIGHT
    private val halfMapW = mapWidth / 2f
    private val halfMapH = mapHeight / 2f

    val stats = PlayerStats().also { it.recalculate() }
    /** 플레이어 (원점 = 맵 가운데) */
    val player = Player(character, stats)

    var hitListener: HitListener? = null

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
        for (i in enemies.indices) enemies[i].update(dt, player.position, halfMapW, halfMapH)
        rebuildGrid()
        separateEnemies(dt)
        applyContactDamage()

        sortEnemiesForDraw()

        // 프레임 끝에서 한 번만 승패 판정 (3.2). 승리(보스 처치)는 C3
        rules.evaluate(victory = false, defeat = player.isDead)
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

    /** 무기 판정 범위에 더하는 적 반경 최댓값 (정예·보스는 C3) */
    private fun maxEnemyRadius(): Float = MAX_NORMAL_RADIUS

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
        /** 일반 적 A~D 중 가장 큰 충돌 반경 */
        val MAX_NORMAL_RADIUS = maxOf(
            GameConfig.ENEMY_A.radius, GameConfig.ENEMY_B.radius, GameConfig.ENEMY_C.radius, GameConfig.ENEMY_D.radius,
        )
    }
}
