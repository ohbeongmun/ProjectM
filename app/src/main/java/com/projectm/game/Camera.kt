package com.projectm.game

import com.projectm.config.GameConfig

/**
 * 직접 만든 카메라 (명세서 2장). 보이는 세로 길이는 고정, 가로는 화면 비율에 따름.
 * 플레이어를 따라가되 맵 끝에서 멈춘다 (10.1). 세계 좌표는 y 가 위로 갈수록 커진다.
 */
class Camera {
    /** 화면 가로/세로 비율. 그리는 쪽(GameCanvas)이 화면 크기를 알 때 넣는다 */
    var aspect = 16f / 9f

    val viewHeight: Float get() = GameConfig.CAMERA_VIEW_HEIGHT
    val viewWidth: Float get() = viewHeight * aspect

    /** 보이는 영역 가운데 */
    val center = Vec2()

    val left: Float get() = center.x - viewWidth / 2f
    val bottom: Float get() = center.y - viewHeight / 2f
    val right: Float get() = center.x + viewWidth / 2f
    val top: Float get() = center.y + viewHeight / 2f

    /** [target] 을 따라가되 맵(원점 중심 [mapW]×[mapH]) 밖이 보이지 않게 멈춘다 */
    fun follow(target: Vec2, mapW: Float, mapH: Float) {
        center.x = clamp(target.x, mapW / 2f, viewWidth / 2f)
        center.y = clamp(target.y, mapH / 2f, viewHeight / 2f)
    }

    private fun clamp(value: Float, halfMap: Float, halfView: Float): Float =
        if (halfView >= halfMap) 0f else value.coerceIn(-halfMap + halfView, halfMap - halfView)
}
