package com.projectm.data

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.JsonValue

/** map.json 에서 읽은 값 (명세서 7.6): 바닥 색, 격자 간격·색, 경계 색. */
class MapData private constructor(
    val floorColor: Color,
    val gridSpacing: Float,
    val gridLineWidth: Float,
    val gridColor: Color,
    val edgeWidth: Float,
    val edgeColor: Color,
) {
    companion object {
        fun from(root: JsonValue): MapData {
            val r = DataReader(DataFile.MAP.fileName)
            val floor = r.obj(root, "floor")
            val grid = r.obj(root, "grid")
            val edge = r.obj(root, "edge")
            val spacing = r.float(grid, "spacing")
            if (spacing <= 0f) r.fail(grid, "spacing", "0보다 커야 합니다")
            return MapData(
                floorColor = r.color(floor, "color"),
                gridSpacing = spacing,
                gridLineWidth = r.float(grid, "lineWidth"),
                gridColor = r.color(grid, "color"),
                edgeWidth = r.float(edge, "width"),
                edgeColor = r.color(edge, "color"),
            )
        }
    }
}
