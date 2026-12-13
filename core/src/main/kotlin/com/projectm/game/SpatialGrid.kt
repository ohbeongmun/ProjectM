package com.projectm.game

import com.badlogic.gdx.utils.Array
import com.projectm.entities.Enemy
import kotlin.math.floor

/**
 * 격자 공간 분할 (명세서 7.5). 맵을 일정 크기 칸으로 나누고 칸마다 적을 담아,
 * 충돌·공격 판정 때 모든 적이 아니라 주변 칸의 적만 검사한다.
 * 매 프레임 [clear] → [insert] 로 다시 채운다. 내부 배열은 재사용해 매 프레임 객체를 만들지 않는다.
 */
class SpatialGrid(
    private val minX: Float,
    private val minY: Float,
    width: Float,
    height: Float,
    private val cellSize: Float,
) {
    private val cols = maxOf(1, kotlin.math.ceil(width / cellSize).toInt())
    private val rows = maxOf(1, kotlin.math.ceil(height / cellSize).toInt())

    /** 칸마다 첫 항목 번호 (-1 = 비어 있음) */
    private val heads = IntArray(cols * rows) { EMPTY }
    /** 같은 칸의 다음 항목 번호 */
    private var next = IntArray(INITIAL_CAPACITY)
    private val items = Array<Enemy>(false, INITIAL_CAPACITY)

    fun clear() {
        heads.fill(EMPTY)
        items.clear()
    }

    fun insert(enemy: Enemy) {
        val index = items.size
        items.add(enemy)
        if (index >= next.size) next = next.copyOf(next.size * 2) // 적이 크게 늘 때만
        val cell = cellIndex(enemy.position.x, enemy.position.y)
        next[index] = heads[cell]
        heads[cell] = index
    }

    /**
     * (x, y)에서 [radius] 안에 있을 수 있는 적을 [out]에 담는다 (칸 단위라 실제 거리는 호출 쪽에서 확인).
     */
    fun query(x: Float, y: Float, radius: Float, out: Array<Enemy>) {
        out.clear()
        val c0 = col(x - radius)
        val c1 = col(x + radius)
        val r0 = row(y - radius)
        val r1 = row(y + radius)
        for (r in r0..r1) {
            for (c in c0..c1) {
                var i = heads[r * cols + c]
                while (i != EMPTY) {
                    out.add(items[i])
                    i = next[i]
                }
            }
        }
    }

    private fun col(x: Float): Int = floor((x - minX) / cellSize).toInt().coerceIn(0, cols - 1)
    private fun row(y: Float): Int = floor((y - minY) / cellSize).toInt().coerceIn(0, rows - 1)
    private fun cellIndex(x: Float, y: Float): Int = row(y) * cols + col(x)

    private companion object {
        const val EMPTY = -1
        const val INITIAL_CAPACITY = 256
    }
}
