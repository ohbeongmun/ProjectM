package com.projectm.map

import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.projectm.data.MapData
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * 바닥을 임시 도형으로 그린다 (명세서 7.6): 어두운 녹회색 단색 + 옅은 격자선 + 가장자리 어두운 띠.
 * 화면에 보이는 부분만 그린다.
 */
class MapRenderer(private val config: MapData) {

    // 이번 프레임에 보이는 맵 범위 (fillClipped 가 쓴다)
    private var viewL = 0f
    private var viewB = 0f
    private var viewR = 0f
    private var viewT = 0f

    /** [shapes]는 Filled 모드로 begin 된 상태여야 한다. */
    fun draw(shapes: ShapeRenderer, camera: OrthographicCamera, map: TileMap) {
        val halfW = camera.viewportWidth * camera.zoom / 2f
        val halfH = camera.viewportHeight * camera.zoom / 2f
        viewL = max(camera.position.x - halfW, map.minX)
        viewR = min(camera.position.x + halfW, map.maxX)
        viewB = max(camera.position.y - halfH, map.minY)
        viewT = min(camera.position.y + halfH, map.maxY)
        if (viewR <= viewL || viewT <= viewB) return

        // 바닥
        shapes.color = config.floorColor
        shapes.rect(viewL, viewB, viewR - viewL, viewT - viewB)

        // 격자: 원점을 지나는 간격 선
        shapes.color = config.gridColor
        val s = config.gridSpacing
        val w = config.gridLineWidth
        var gx = ceil(viewL / s) * s
        while (gx <= viewR) {
            shapes.rect(gx - w / 2f, viewB, w, viewT - viewB)
            gx += s
        }
        var gy = ceil(viewB / s) * s
        while (gy <= viewT) {
            shapes.rect(viewL, gy - w / 2f, viewR - viewL, w)
            gy += s
        }

        // 경계: 가장자리 띠 네 개를 더 어두운 색으로
        shapes.color = config.edgeColor
        val e = config.edgeWidth
        fillClipped(shapes, map.minX, map.minY, map.maxX, map.minY + e) // 아래
        fillClipped(shapes, map.minX, map.maxY - e, map.maxX, map.maxY) // 위
        fillClipped(shapes, map.minX, map.minY + e, map.minX + e, map.maxY - e) // 왼쪽
        fillClipped(shapes, map.maxX - e, map.minY + e, map.maxX, map.maxY - e) // 오른쪽
    }

    /** (x0, y0)~(x1, y1) 사각형 중 보이는 부분만 채운다 */
    private fun fillClipped(shapes: ShapeRenderer, x0: Float, y0: Float, x1: Float, y1: Float) {
        val l = max(x0, viewL)
        val r = min(x1, viewR)
        val b = max(y0, viewB)
        val t = min(y1, viewT)
        if (r > l && t > b) shapes.rect(l, b, r - l, t - b)
    }
}
