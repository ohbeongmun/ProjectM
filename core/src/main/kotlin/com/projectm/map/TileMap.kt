package com.projectm.map

/**
 * 맵 범위 (명세서 7.1). 맵은 원점 중심이라 왼쪽 아래 모서리가 (-width/2, -height/2) 이다.
 * 장애물과 충돌은 없다. 맵 경계만 플레이어와 적의 이동을 막는다.
 * 간소화판에서는 타일을 쓰지 않아 크기만 갖는다 (이름은 그대로 둠).
 */
class TileMap(val width: Int, val height: Int) {

    /** 맵 경계 (월드 좌표, u) */
    val minX: Float = -width / 2f
    val minY: Float = -height / 2f
    val maxX: Float = minX + width
    val maxY: Float = minY + height
}
