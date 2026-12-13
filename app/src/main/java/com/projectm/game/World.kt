package com.projectm.game

import com.projectm.config.GameConfig

/**
 * 한 판의 게임 세계 (명세서 4.2). Compose 상태가 아닌 일반 Kotlin 객체이고, 게임 루프만 [update] 로 고친다.
 * C1: 플레이어 원 하나와 조이스틱 이동만. 적·무기·드롭은 C2 에서 libGDX core 에서 옮겨 온다.
 */
class World(val character: CharacterId) {

    /** 입력 (TouchLayer 가 쓰고 게임 루프가 읽는다, 명세서 13장) */
    class Input {
        /** 이동 방향 단위 벡터. 멈춤이면 0 */
        val move = Vec2()
    }

    val input = Input()
    val camera = Camera()

    val mapWidth = GameConfig.MAP_WIDTH
    val mapHeight = GameConfig.MAP_HEIGHT

    /** 플레이어 위치 (원점 = 맵 가운데) */
    val playerPos = Vec2()
    val playerRadius = GameConfig.PLAYER_RADIUS
    /** 마지막 이동 방향 (회피·조준형 무기용, 7.2) */
    val lastMoveDir = Vec2(1f, 0f)

    /** 게임 시간 (초). Playing 일 때만 흐른다 */
    var time = 0f
        private set

    fun update(dt: Float) {
        time += dt
        movePlayer(dt)
        camera.follow(playerPos, mapWidth, mapHeight)
    }

    /** 방향만 쓰고 항상 최고 속도 (7.2). 맵 경계를 넘지 못한다 */
    private fun movePlayer(dt: Float) {
        val dir = input.move
        if (dir.isZero) return
        lastMoveDir.set(dir)
        val step = GameConfig.PLAYER_MOVE_SPEED * dt
        val halfW = mapWidth / 2f - playerRadius
        val halfH = mapHeight / 2f - playerRadius
        playerPos.x = (playerPos.x + dir.x * step).coerceIn(-halfW, halfW)
        playerPos.y = (playerPos.y + dir.y * step).coerceIn(-halfH, halfH)
    }
}
