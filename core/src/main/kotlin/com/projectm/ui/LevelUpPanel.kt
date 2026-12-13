package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.utils.Align
import com.projectm.data.BalanceData
import com.projectm.data.PassiveData
import com.projectm.data.WeaponData
import com.projectm.progression.LevelUpChoice

/**
 * 레벨업 패널 (명세서 6.2).
 * 화면을 어둡게 덮고 가운데에 카드 3장(각 화면 폭의 약 25%). 카드를 탭하면 [onPick].
 * 열린 직후 잠깐은 터치를 무시한다 (이동 중이던 손가락이 바로 카드를 고르지 않도록).
 * 문구는 [Texts]: "신규", "진화: X 필요"(무기 카드), "X 진화 재료"(패시브 카드).
 */
class LevelUpPanel(
    private val shapes: ShapeRenderer,
    private val fonts: Fonts,
    private val texts: Texts,
    private val weapons: WeaponData,
    private val passives: PassiveData,
    private val fallback: BalanceData.LevelUpFallback,
    private val onPick: (LevelUpChoice) -> Unit,
) : Actor() {

    private val font = fonts.font
    private val layout = GlyphLayout()

    private val choices = ArrayList<LevelUpChoice>(MAX_CARDS)
    // 카드별 글자. 패널을 열 때 한 번만 만든다
    private val titles = Array(MAX_CARDS) { "" }
    private val levelTexts = Array(MAX_CARDS) { "" }
    private val descs = Array(MAX_CARDS) { "" }
    private val hints = Array(MAX_CARDS) { "" }

    private var inputDelayLeft = 0f
    /** 누른 카드. 같은 카드에서 손을 떼야 고른다 */
    private var pressedIndex = -1

    // 카드 배치 (draw 와 터치 판정이 같이 쓴다)
    private var cardWidth = 0f
    private var cardHeight = 0f
    private var cardGap = 0f
    private var cardsLeft = 0f
    private var cardsBottom = 0f

    init {
        isVisible = false
        addListener(object : InputListener() {
            override fun touchDown(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int): Boolean {
                pressedIndex = if (inputDelayLeft > 0f) -1 else cardAt(x, y)
                return true // 패널 뒤로 터치가 새지 않도록 항상 받는다
            }

            override fun touchUp(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int) {
                val index = pressedIndex
                pressedIndex = -1
                if (!isVisible || inputDelayLeft > 0f || index < 0) return
                if (cardAt(x, y) == index) onPick(choices[index])
            }
        })
    }

    fun show(cards: List<LevelUpChoice>) {
        choices.clear()
        for (i in 0 until minOf(cards.size, MAX_CARDS)) {
            val c = cards[i]
            choices.add(c)
            buildTexts(i, c)
        }
        inputDelayLeft = INPUT_DELAY
        pressedIndex = -1
        isVisible = true
    }

    fun hide() {
        isVisible = false
        pressedIndex = -1
    }

    private fun buildTexts(i: Int, c: LevelUpChoice) {
        when (c.kind) {
            LevelUpChoice.Kind.Evolve -> {
                val info = weapons.info(c.weapon!!)
                titles[i] = texts.evolutionName(info)
                levelTexts[i] = texts.evolve
                descs[i] = texts.evolutionDesc(info)
                hints[i] = texts.name(info) + " + " + texts.name(passives[info.pairPassive])
            }
            LevelUpChoice.Kind.WeaponUp, LevelUpChoice.Kind.NewWeapon -> {
                val info = weapons.info(c.weapon!!)
                titles[i] = texts.name(info)
                levelTexts[i] = levelText(c)
                descs[i] = texts.levelDesc(info, c.toLevel)
                hints[i] = texts.weaponHint(texts.name(passives[info.pairPassive]))
            }
            LevelUpChoice.Kind.PassiveUp, LevelUpChoice.Kind.NewPassive -> {
                val info = passives[c.passive!!]
                titles[i] = texts.name(info)
                levelTexts[i] = levelText(c)
                descs[i] = texts.desc(info)
                hints[i] = texts.passiveHint(texts.name(weapons.info(info.pairWeapon)))
            }
            LevelUpChoice.Kind.Heal -> {
                titles[i] = texts.heal
                levelTexts[i] = ""
                descs[i] = texts.healDesc(Math.round(fallback.healRatio * 100f))
                hints[i] = ""
            }
            LevelUpChoice.Kind.Souls -> {
                titles[i] = texts.souls
                levelTexts[i] = ""
                descs[i] = texts.soulsDesc(fallback.souls)
                hints[i] = ""
            }
        }
    }

    private fun levelText(c: LevelUpChoice): String =
        if (c.fromLevel <= 0) texts.newItem else texts.levelChange(c.fromLevel, c.toLevel)

    override fun act(delta: Float) {
        super.act(delta)
        if (inputDelayLeft > 0f) inputDelayLeft -= delta
    }

    private fun computeLayout() {
        val count = choices.size.coerceAtLeast(1)
        cardWidth = width * CARD_WIDTH_RATIO
        cardGap = width * CARD_GAP_RATIO
        cardHeight = height * CARD_HEIGHT_RATIO
        val total = cardWidth * count + cardGap * (count - 1)
        cardsLeft = x + (width - total) / 2f
        cardsBottom = y + (height - cardHeight) / 2f - height * CARDS_DROP_RATIO
    }

    /** 액터 좌표 (x, y)에 있는 카드 번호, 없으면 -1 */
    private fun cardAt(localX: Float, localY: Float): Int {
        computeLayout()
        val px = x + localX
        val py = y + localY
        if (py < cardsBottom || py > cardsBottom + cardHeight) return -1
        for (i in 0 until choices.size) {
            val cx = cardsLeft + i * (cardWidth + cardGap)
            if (px >= cx && px <= cx + cardWidth) return i
        }
        return -1
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        computeLayout()

        batch.end()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapes.projectionMatrix = batch.projectionMatrix
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = DIM
        shapes.rect(x, y, width, height)
        val border = UiScale.dp(BORDER_DP)
        for (i in 0 until choices.size) {
            val cx = cardsLeft + i * (cardWidth + cardGap)
            shapes.color = if (i == pressedIndex) CARD_BORDER_PRESSED else CARD_BORDER
            shapes.rect(cx, cardsBottom, cardWidth, cardHeight)
            shapes.color = if (inputDelayLeft > 0f) CARD_FILL_WAIT else CARD_FILL
            shapes.rect(cx + border, cardsBottom + border, cardWidth - border * 2f, cardHeight - border * 2f)
        }
        shapes.end()
        batch.begin()

        // 제목
        font.color = Color.WHITE
        fonts.scale(TITLE_SCALE)
        layout.setText(font, texts.levelUpTitle)
        font.draw(batch, layout, x + (width - layout.width) / 2f, cardsBottom + cardHeight + UiScale.dp(16f) + layout.height)

        val pad = UiScale.dp(PAD_DP)
        for (i in 0 until choices.size) {
            val cx = cardsLeft + i * (cardWidth + cardGap)
            val innerX = cx + pad
            val innerW = cardWidth - pad * 2f
            var ty = cardsBottom + cardHeight - pad

            font.color = Color.WHITE
            fonts.scale(NAME_SCALE)
            layout.setText(font, titles[i], Color.WHITE, innerW, Align.center, true)
            font.draw(batch, layout, innerX, ty)
            ty -= layout.height + UiScale.dp(10f)

            if (levelTexts[i].isNotEmpty()) {
                val c = when {
                    choices[i].kind == LevelUpChoice.Kind.Evolve -> EVOLVE_COLOR
                    choices[i].fromLevel <= 0 -> NEW_COLOR
                    else -> LEVEL_COLOR
                }
                fonts.scale(LEVEL_SCALE)
                layout.setText(font, levelTexts[i], c, innerW, Align.center, true)
                font.draw(batch, layout, innerX, ty)
                ty -= layout.height + UiScale.dp(14f)
            }

            fonts.scale(DESC_SCALE)
            layout.setText(font, descs[i], DESC_COLOR, innerW, Align.center, true)
            font.draw(batch, layout, innerX, ty)

            // 진화 힌트: 카드 아래쪽
            if (hints[i].isNotEmpty()) {
                fonts.scale(HINT_SCALE)
                layout.setText(font, hints[i], HINT_COLOR, innerW, Align.center, true)
                font.draw(batch, layout, innerX, cardsBottom + pad + layout.height)
            }
        }
    }

    private companion object {
        const val MAX_CARDS = 3
        /** 열린 직후 터치를 무시하는 시간 (초). UI 반응 시간이라 밸런스 수치가 아님 */
        const val INPUT_DELAY = 0.25f

        // 배치·임시 그래픽 (밸런스 수치가 아님)
        const val CARD_WIDTH_RATIO = 0.25f
        const val CARD_GAP_RATIO = 0.03f
        const val CARD_HEIGHT_RATIO = 0.55f
        const val CARDS_DROP_RATIO = 0.03f
        const val BORDER_DP = 3f
        const val PAD_DP = 12f
        const val TITLE_SCALE = 2.4f
        const val NAME_SCALE = 1.7f
        const val LEVEL_SCALE = 1.3f
        const val DESC_SCALE = 1.15f
        const val HINT_SCALE = 1.0f

        val DIM = Color(0f, 0f, 0f, 0.6f)
        val CARD_FILL: Color = Color.valueOf("2A3140")
        val CARD_FILL_WAIT: Color = Color.valueOf("222833")
        val CARD_BORDER: Color = Color.valueOf("8A94A8")
        val CARD_BORDER_PRESSED: Color = Color.valueOf("FFD866")
        val NEW_COLOR: Color = Color.valueOf("FFD866")
        val EVOLVE_COLOR: Color = Color.valueOf("FF8AD8")
        val LEVEL_COLOR: Color = Color.valueOf("9FE0A0")
        val DESC_COLOR: Color = Color.valueOf("E0E4EC")
        val HINT_COLOR: Color = Color.valueOf("B79CFF")
    }
}
