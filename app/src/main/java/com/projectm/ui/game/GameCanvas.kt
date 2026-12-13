package com.projectm.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.projectm.config.GameConfig
import com.projectm.game.GameViewModel
import com.projectm.game.World
import kotlin.math.ceil

private val FLOOR = Color(GameConfig.FLOOR_COLOR)
private val GRID = Color(GameConfig.GRID_COLOR)
private val EDGE = Color(GameConfig.EDGE_COLOR)
private val OUTLINE = Color(0xFF1A1A1A)

/**
 * 게임 세계 전체를 그리는 Canvas 하나 (명세서 2장, 15장).
 * [GameViewModel.frameTick] 은 **그리기 람다 안에서만** 읽는다. 그래서 루프가 tick 을 올리면
 * 재구성 없이 다시 그리기만 일어난다 (4.2). 그리기 람다 안에서는 새 객체를 만들지 않는다.
 */
@Composable
fun GameCanvas(vm: GameViewModel, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        // 이 읽기가 다시 그리기의 신호다 (값 자체는 쓰지 않음)
        vm.frameTick
        val world = vm.world
        world.camera.aspect = size.width / size.height
        world.camera.follow(world.playerPos, world.mapWidth, world.mapHeight)
        val scale = size.height / world.camera.viewHeight
        drawFloor(world, scale)
        drawPlayer(world, scale)
    }
}

/** 세계 x → 화면 x */
private fun sx(world: World, wx: Float, scale: Float): Float = (wx - world.camera.left) * scale

/** 세계 y → 화면 y (세계는 위가 +, 화면은 아래가 +) */
private fun DrawScope.sy(world: World, wy: Float, scale: Float): Float = size.height - (wy - world.camera.bottom) * scale

/** 바닥 (10.6): 경계 띠 → 안쪽 단색 → 격자. 화면에 보이는 부분만 */
private fun DrawScope.drawFloor(world: World, scale: Float) {
    drawRect(EDGE)
    val inner = world.mapWidth / 2f - GameConfig.EDGE_WIDTH
    val innerTop = world.mapHeight / 2f - GameConfig.EDGE_WIDTH
    val x0 = sx(world, -inner, scale)
    val y0 = sy(world, innerTop, scale)
    drawRect(
        FLOOR,
        topLeft = Offset(x0, y0),
        size = Size(sx(world, inner, scale) - x0, sy(world, -innerTop, scale) - y0),
    )

    val cam = world.camera
    val spacing = GameConfig.GRID_SPACING
    val stroke = 1f
    var gx = ceil(cam.left / spacing) * spacing
    while (gx <= cam.right) {
        val x = sx(world, gx, scale)
        drawLine(GRID, Offset(x, 0f), Offset(x, size.height), stroke)
        gx += spacing
    }
    var gy = ceil(cam.bottom / spacing) * spacing
    while (gy <= cam.top) {
        val y = sy(world, gy, scale)
        drawLine(GRID, Offset(0f, y), Offset(size.width, y), stroke)
        gy += spacing
    }
}

/** 플레이어 (15장): 캐릭터 색 원 + 어두운 테두리 */
private fun DrawScope.drawPlayer(world: World, scale: Float) {
    val center = Offset(sx(world, world.playerPos.x, scale), sy(world, world.playerPos.y, scale))
    val r = world.playerRadius * scale
    drawCircle(OUTLINE, radius = r * OUTLINE_RATIO, center = center)
    drawCircle(Color(world.character.color), radius = r, center = center)
}

/** 테두리 굵기: 반지름의 15% */
private const val OUTLINE_RATIO = 1.15f
