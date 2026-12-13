package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.projectm.data.BalanceData

/**
 * 회피 버튼 (명세서 4.3). 오른쪽 아래, 지름은 balance.json.
 * 쿨타임 중에는 어두워지고 테두리가 원형으로 차오른다.
 */
class DodgeButton(
    private val shapes: ShapeRenderer,
    controls: BalanceData.Controls,
    private val onPress: () -> Unit,
) : Actor() {

    private val diameterDp = controls.dodgeButtonDiameterDp

    /** 0 = 방금 사용, 1 = 사용 가능. GameScreen이 매 프레임 넣는다. */
    var readyProgress = 1f

    init {
        addListener(object : InputListener() {
            override fun touchDown(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int): Boolean {
                val r = width / 2f
                val dx = x - r
                val dy = y - r
                if (dx * dx + dy * dy > r * r) return false
                onPress()
                return true
            }
        })
    }

    /** 화면 크기가 바뀔 때 오른쪽 아래(안전 영역 안)에 다시 놓는다. */
    fun layout(screenWidth: Float) {
        val d = UiScale.dp(diameterDp)
        val margin = UiScale.dp(MARGIN_DP)
        setSize(d, d)
        setPosition(
            screenWidth - Gdx.graphics.safeInsetRight - margin - d,
            Gdx.graphics.safeInsetBottom + margin,
        )
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val r = width / 2f
        val cx = x + r
        val cy = y + r
        val ring = UiScale.dp(RING_DP)
        val ready = readyProgress >= 1f

        batch.end()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapes.projectionMatrix = batch.projectionMatrix
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        // 테두리 바탕 → 차오르는 테두리(12시 방향에서 시계 방향) → 안쪽
        shapes.color = RING_BACK
        shapes.circle(cx, cy, r, 48)
        shapes.color = RING_FILL
        if (ready) shapes.circle(cx, cy, r, 48) else shapes.arc(cx, cy, r, 90f, -360f * readyProgress, 48)
        shapes.color = if (ready) INNER_READY else INNER_COOLDOWN
        shapes.circle(cx, cy, r - ring, 48)
        // 임시 아이콘: 오른쪽을 가리키는 두 겹 화살표 모양 (글꼴은 7단계)
        shapes.color = if (ready) ICON_READY else ICON_COOLDOWN
        val s = r * 0.28f
        shapes.triangle(cx - s * 1.2f, cy + s, cx - s * 1.2f, cy - s, cx - s * 0.1f, cy)
        shapes.triangle(cx - s * 0.1f, cy + s, cx - s * 0.1f, cy - s, cx + s, cy)
        shapes.end()
        batch.begin()
    }

    private companion object {
        const val MARGIN_DP = 24f
        const val RING_DP = 4f
        val RING_BACK = Color(1f, 1f, 1f, 0.15f)
        val RING_FILL = Color(1f, 1f, 1f, 0.75f)
        val INNER_READY = Color(1f, 1f, 1f, 0.30f)
        val INNER_COOLDOWN = Color(0f, 0f, 0f, 0.45f)
        val ICON_READY = Color(1f, 1f, 1f, 0.85f)
        val ICON_COOLDOWN = Color(1f, 1f, 1f, 0.30f)
    }
}
