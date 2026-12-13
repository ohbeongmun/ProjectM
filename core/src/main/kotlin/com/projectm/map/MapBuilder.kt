package com.projectm.map

/**
 * 판 시작 시 맵을 만든다 (명세서 7.6). 간소화판은 단색 바닥 + 격자라 크기만 정하면 된다.
 * 바닥·격자·경계 색은 map.json 이고 그리기는 [MapRenderer] 가 한다.
 */
object MapBuilder {
    fun build(width: Int, height: Int): TileMap = TileMap(width, height)
}
