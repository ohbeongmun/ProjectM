package com.projectm.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.projectm.config.GameConfig
import com.projectm.game.GameViewModel
import com.projectm.game.World
import com.projectm.game.entities.Boss
import com.projectm.game.entities.Pickup
import com.projectm.game.entities.Projectile
import com.projectm.game.weapons.Aura
import com.projectm.game.weapons.Slash
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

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
    // 방향 화살표용 Path. 매 프레임 새로 만들지 않고 reset 해서 다시 쓴다
    val arrow = remember { Path() }
    Canvas(modifier) {
        // 이 읽기가 다시 그리기의 신호다 (값 자체는 쓰지 않음)
        vm.frameTick
        val world = vm.world
        world.camera.aspect = size.width / size.height
        world.camera.follow(world.player.position, world.mapWidth, world.mapHeight)
        val scale = size.height / world.camera.viewHeight
        drawFloor(world, scale)
        drawPickups(world, scale, arrow)
        drawWeaponsUnder(world, scale)
        drawBossTelegraph(world, scale)
        drawEnemies(world, scale)
        drawPlayer(world, scale, arrow)
        drawProjectiles(world, scale)
        drawEnemyBullets(world, scale)
        drawWeaponsOver(world, scale)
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

/** 화면 밖이면 true (그리지 않는다, 15장). [r] 은 물체 반지름 */
private fun outOfView(world: World, x: Float, y: Float, r: Float): Boolean {
    val c = world.camera
    return x + r < c.left || x - r > c.right || y + r < c.bottom || y - r > c.top
}

/** 적 (15장): 색 원. 맞으면 0.1초 흰색. World 가 y 큰 순서로 정렬해 두어 아래쪽 적이 앞에 보인다 */
private fun DrawScope.drawEnemies(world: World, scale: Float) {
    val enemies = world.enemies
    for (i in enemies.indices) {
        val e = enemies[i]
        if (e is Boss) {
            drawBoss(world, e, scale)
            continue
        }
        val drawRadius = if (e.isElite) GameConfig.ELITE_DRAW_RADIUS else e.radius
        if (outOfView(world, e.position.x, e.position.y, drawRadius)) continue
        val center = Offset(sx(world, e.position.x, scale), sy(world, e.position.y, scale))
        // 정예: 원본 색 지름 1.5u 원 + 굵은 흰 테두리 (10.3)
        if (e.isElite) drawCircle(Color.White, radius = drawRadius * scale, center = center)
        val bodyRadius = if (e.isElite) drawRadius - GameConfig.ELITE_BORDER_WIDTH else e.radius
        drawCircle(
            if (e.flashTimeLeft > 0f) Color.White else Color(e.color),
            radius = bodyRadius * scale,
            center = center,
        )
    }
}

/** 드롭 (15장): 경험치 젬 = 청록 마름모(합쳐진 젬은 크게), 회복 = 흰 십자. 마름모 Path 는 재사용한다 */
private fun DrawScope.drawPickups(world: World, scale: Float, path: Path) {
    val list = world.pickups
    for (i in list.indices) {
        val p = list[i]
        if (outOfView(world, p.position.x, p.position.y, GameConfig.CHEST_HALF_SIZE)) continue
        val cx = sx(world, p.position.x, scale)
        val cy = sy(world, p.position.y, scale)
        when (p.kind) {
            Pickup.Kind.Exp -> {
                val s = (if (p.value >= BIG_GEM_VALUE) BIG_GEM_SIZE else GEM_SIZE) * scale
                path.reset()
                path.moveTo(cx - s, cy)
                path.lineTo(cx, cy - s * GEM_TALL)
                path.lineTo(cx + s, cy)
                path.lineTo(cx, cy + s * GEM_TALL)
                path.close()
                drawPath(path, GEM_COLOR)
            }
            Pickup.Kind.Chest -> {
                val half = GameConfig.CHEST_HALF_SIZE * scale
                drawRect(CHEST_COLOR, Offset(cx - half, cy - half), Size(half * 2f, half * 2f))
            }
            Pickup.Kind.Heal -> {
                val arm = HEAL_ARM * scale
                val thick = HEAL_THICK * scale
                drawRect(Color.White, Offset(cx - arm, cy - thick), Size(arm * 2f, thick * 2f))
                drawRect(Color.White, Offset(cx - thick, cy - arm), Size(thick * 2f, arm * 2f))
            }
        }
    }
}

/** 보스 (8.2): 지름 2u 진한 보라 원 + 굵은 흰 테두리. 발광 중 몸이 흰색으로 섞이고, 2페이즈 전환 때 깜빡인다 */
private fun DrawScope.drawBoss(world: World, boss: Boss, scale: Float) {
    if (boss.blinkHidden) return
    val r = GameConfig.BOSS_DRAW_RADIUS
    if (outOfView(world, boss.position.x, boss.position.y, r)) return
    val center = Offset(sx(world, boss.position.x, scale), sy(world, boss.position.y, scale))
    drawCircle(Color.White, radius = r * scale, center = center)
    val body = if (boss.flashTimeLeft > 0f) Color.White else lerp(Color(boss.color), Color.White, boss.glow)
    drawCircle(body, radius = (r - GameConfig.BOSS_BORDER_WIDTH) * scale, center = center)
}

/** 보스 예고: 돌진선(반투명 붉은 띠)과 조준 연사의 얇은 조준선. 적 아래에 그린다 */
private fun DrawScope.drawBossTelegraph(world: World, scale: Float) {
    val boss = world.boss ?: return
    if (!boss.alive) return
    val bx = sx(world, boss.position.x, scale)
    val by = sy(world, boss.position.y, scale)
    if (boss.showDashLine) {
        val len = boss.dashLength * scale
        drawLine(
            DASH_LINE_COLOR,
            Offset(bx, by),
            Offset(bx + boss.dashDirX * len, by - boss.dashDirY * len),
            strokeWidth = boss.dashWidth * scale,
        )
    } else if (boss.showAimLine) {
        val len = AIM_LINE_LENGTH * scale
        drawLine(
            AIM_LINE_COLOR,
            Offset(bx, by),
            Offset(bx + boss.dashDirX * len, by - boss.dashDirY * len),
            strokeWidth = AIM_LINE_WIDTH,
        )
    }
}

/** 보스 탄 (13장): 지름 0.2u 분홍 원 + 흰 테두리 */
private fun DrawScope.drawEnemyBullets(world: World, scale: Float) {
    val list = world.enemyBullets
    for (i in list.indices) {
        val b = list[i]
        if (outOfView(world, b.position.x, b.position.y, b.radius)) continue
        val center = Offset(sx(world, b.position.x, scale), sy(world, b.position.y, scale))
        drawCircle(Color.White, radius = b.radius * scale, center = center)
        drawCircle(BULLET_COLOR, radius = (b.radius - BULLET_BORDER) * scale, center = center)
    }
}

/** 적 아래에 그리는 무기: 오라는 반투명 노란 원, 항상 표시 (15장) */
private fun DrawScope.drawWeaponsUnder(world: World, scale: Float) {
    val weapons = world.inventory.weapons
    for (i in weapons.indices) {
        val w = weapons[i]
        if (w is Aura) {
            val p = world.player.position
            drawCircle(
                AURA_COLOR,
                radius = w.radius(world) * scale,
                center = Offset(sx(world, p.x, scale), sy(world, p.y, scale)),
            )
        }
    }
}

/** 캐릭터 위에 그리는 무기: 베기 부채꼴. 휘두른 뒤 짧게 옅어지며 캐릭터를 따라간다 (15장) */
private fun DrawScope.drawWeaponsOver(world: World, scale: Float) {
    val weapons = world.inventory.weapons
    for (i in weapons.indices) {
        val w = weapons[i]
        if (w is Slash) {
            val strength = w.effectStrength
            if (strength <= 0f) continue
            val p = world.player.position
            val offset = GameConfig.SLASH_OFFSET
            val ax = p.x + cos(w.effectAngle) * offset
            val ay = p.y + sin(w.effectAngle) * offset
            val r = w.effectRadius * scale
            val center = Offset(sx(world, ax, scale), sy(world, ay, scale))
            // 세계 각도는 반시계, 화면 각도는 시계 방향이라 부호를 뒤집는다
            val aimDeg = Math.toDegrees(w.effectAngle.toDouble()).toFloat()
            drawArc(
                SLASH_COLOR,
                startAngle = -(aimDeg + GameConfig.SLASH_ARC_DEG / 2f),
                sweepAngle = GameConfig.SLASH_ARC_DEG,
                useCenter = true,
                topLeft = Offset(center.x - r, center.y - r),
                size = Size(r * 2f, r * 2f),
                alpha = strength,
            )
        }
    }
}

/** 투사체 (15장): 단검 = 흰 짧은 막대, 유도 구슬 = 하늘색 작은 원 + 옅은 빛 */
private fun DrawScope.drawProjectiles(world: World, scale: Float) {
    val list = world.projectiles
    for (i in list.indices) {
        val p = list[i]
        if (outOfView(world, p.position.x, p.position.y, BLADE_HALF_LENGTH)) continue
        val cx = sx(world, p.position.x, scale)
        val cy = sy(world, p.position.y, scale)
        when (p.style) {
            Projectile.Style.Blade -> {
                // 화면은 y 가 아래로 +, 세계 방향의 y 는 뒤집는다
                val hx = p.direction.x * BLADE_HALF_LENGTH * scale
                val hy = -p.direction.y * BLADE_HALF_LENGTH * scale
                drawLine(Color.White, Offset(cx - hx, cy - hy), Offset(cx + hx, cy + hy), BLADE_WIDTH * scale)
            }
            Projectile.Style.Orb -> {
                drawCircle(ORB_GLOW, radius = p.hitRadius * ORB_GLOW_RATIO * scale, center = Offset(cx, cy))
                drawCircle(ORB_COLOR, radius = p.hitRadius * scale, center = Offset(cx, cy))
            }
        }
    }
}

/**
 * 플레이어 (15장): 캐릭터 색 원 + 어두운 테두리 + 이동 방향 화살표 + 머리 위 체력 바.
 * 피격 무적 중에는 깜빡이고, 회피 무적 중에는 반투명하게 그린다.
 */
private fun DrawScope.drawPlayer(world: World, scale: Float, arrow: Path) {
    val player = world.player
    val px = sx(world, player.position.x, scale)
    val py = sy(world, player.position.y, scale)
    val center = Offset(px, py)
    val r = player.radius * scale

    // 피격 깜빡임: BLINK_PERIOD 의 앞 절반만 보인다
    val blinkHidden = player.hitBlinkTimeLeft > 0f && (player.hitBlinkTimeLeft % BLINK_PERIOD) < BLINK_PERIOD / 2f
    if (!blinkHidden) {
        val alpha = if (player.isDodgeInvincible) DODGE_ALPHA else 1f
        drawCircle(OUTLINE, radius = r * OUTLINE_RATIO, center = center, alpha = alpha)
        drawCircle(Color(world.character.color), radius = r, center = center, alpha = alpha)

        // 이동 방향 화살표: 원 바깥의 작은 삼각형 (화면은 y 가 아래로 +)
        val dx = player.lastMoveDir.x
        val dy = -player.lastMoveDir.y
        val tip = r * ARROW_TIP
        val base = r * ARROW_BASE
        val half = r * ARROW_HALF_WIDTH
        arrow.reset()
        arrow.moveTo(px + dx * tip, py + dy * tip)
        arrow.lineTo(px + dx * base - dy * half, py + dy * base + dx * half)
        arrow.lineTo(px + dx * base + dy * half, py + dy * base - dx * half)
        arrow.close()
        drawPath(arrow, Color.White, alpha = alpha)
    }

    // 체력 바: 머리 위 0.15u, 0.8 × 0.08u (15장)
    val barW = HP_BAR_WIDTH * scale
    val barH = HP_BAR_HEIGHT * scale
    val left = px - barW / 2f
    val top = py - r - HP_BAR_GAP * scale - barH
    drawRect(HP_BACK, topLeft = Offset(left, top), size = Size(barW, barH))
    val ratio = (player.hp / player.maxHp).coerceIn(0f, 1f)
    if (ratio > 0f) drawRect(HP_FILL, topLeft = Offset(left, top), size = Size(barW * ratio, barH))
}

/** 테두리 굵기: 반지름의 15% */
private const val OUTLINE_RATIO = 1.15f
private const val GEM_SIZE = 0.1f
private const val BIG_GEM_SIZE = 0.16f
private const val BIG_GEM_VALUE = 10
private const val GEM_TALL = 1.3f
private const val HEAL_ARM = 0.16f
private const val HEAL_THICK = 0.055f
private val GEM_COLOR = Color(0xFF6FE3C1)
private val DASH_LINE_COLOR = Color(0x66FF3030)
private val AIM_LINE_COLOR = Color(0x99FFFFFF)
private const val AIM_LINE_LENGTH = 20f
private const val AIM_LINE_WIDTH = 2f
private val BULLET_COLOR = Color(0xFFFF5FA8)
private const val BULLET_BORDER = 0.03f
private val AURA_COLOR = Color(0x29FFE64D)
private val SLASH_COLOR = Color(0x8CF2F2FF)
private val CHEST_COLOR = Color(0xFFFFD24A)
private const val BLADE_HALF_LENGTH = 0.22f
private const val BLADE_WIDTH = 0.08f
private const val ORB_GLOW_RATIO = 1.5f
private val ORB_COLOR = Color(0xFF6EC8FF)
private val ORB_GLOW = Color(0x4D6EC8FF)
private const val BLINK_PERIOD = 0.1f
private const val DODGE_ALPHA = 0.5f
private const val ARROW_TIP = 1.6f
private const val ARROW_BASE = 1.2f
private const val ARROW_HALF_WIDTH = 0.3f
private const val HP_BAR_WIDTH = 0.8f
private const val HP_BAR_HEIGHT = 0.08f
private const val HP_BAR_GAP = 0.15f
private val HP_BACK = Color(0xFF3A1010)
private val HP_FILL = Color(0xFFE04848)
