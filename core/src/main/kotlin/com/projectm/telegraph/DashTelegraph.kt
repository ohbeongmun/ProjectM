package com.projectm.telegraph

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer

/**
 * 돌진 예고선 (명세서 9장): 빨간 반투명 직선. 길이·폭은 호출할 때 지정.
 * 얇은 모드(조준 연사 예고)는 폭 [THIN_WIDTH], 길이 [THIN_LENGTH]. 방향은 매 프레임 [aim] 으로 바꿀 수 있다.
 */
class DashTelegraph {

    var visible = false
        private set
    private var x = 0f
    private var y = 0f
    private var dirX = 1f
    private var dirY = 0f
    private var length = 0f
    private var width = 0f

    fun show(x: Float, y: Float, dirX: Float, dirY: Float, length: Float, width: Float) {
        this.length = length
        this.width = width
        aim(x, y, dirX, dirY)
        visible = true
    }

    fun showThin(x: Float, y: Float, dirX: Float, dirY: Float) = show(x, y, dirX, dirY, THIN_LENGTH, THIN_WIDTH)

    /** 시작점과 방향(단위 벡터)을 바꾼다 */
    fun aim(x: Float, y: Float, dirX: Float, dirY: Float) {
        this.x = x
        this.y = y
        this.dirX = dirX
        this.dirY = dirY
    }

    fun hide() {
        visible = false
    }

    /** [shapes]는 Filled 모드 */
    fun draw(shapes: ShapeRenderer) {
        if (!visible) return
        shapes.color = COLOR
        shapes.rectLine(x, y, x + dirX * length, y + dirY * length, width)
    }

    companion object {
        const val THIN_WIDTH = 0.05f
        const val THIN_LENGTH = 8f
        private val COLOR = Color(0.95f, 0.15f, 0.15f, 0.35f)
    }
}
