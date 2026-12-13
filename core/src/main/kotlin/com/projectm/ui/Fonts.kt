package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.utils.Disposable
import kotlin.math.ceil

/**
 * 게임 전체가 함께 쓰는 글꼴 하나 (명세서 11.1).
 * - `assets/fonts/` 에 TTF·OTF 파일이 있으면 FreeType 으로 [chars] 글자만 미리 만든다 (한글)
 * - 없으면 libGDX 기본 영문 글꼴로 진행한다 ([Texts] 가 영어 임시 문구를 쓴다)
 *
 * 크기는 [scale] 로 정한다. 1.0 = 기본 영문 글꼴 1배(약 15dp)이고, 본문은 1.0 이상(14sp 이상)으로 쓴다.
 * 큰 글자도 흐리지 않게 크게 만들어 두고 줄여서 그린다.
 */
class Fonts(fontFile: FileHandle?, chars: String) : Disposable {

    val font: BitmapFont
    /** scale 1.0 을 만들기 위한 배율 (만든 크기 → 기본 글꼴 크기) */
    private val unit: Float

    init {
        if (fontFile == null) {
            font = BitmapFont()
            unit = 1f
        } else {
            val size = ceil(UiScale.dp(BASE_SIZE_DP) * MAX_SCALE).toInt().coerceIn(MIN_PX, MAX_PX)
            val generator = FreeTypeFontGenerator(fontFile)
            val param = FreeTypeFontGenerator.FreeTypeFontParameter().apply {
                this.size = size
                characters = uniqueChars(FreeTypeFontGenerator.DEFAULT_CHARS + chars)
                minFilter = Texture.TextureFilter.Linear
                magFilter = Texture.TextureFilter.Linear
                genMipMaps = false
            }
            font = generator.generateFont(param)
            generator.dispose()
            // 기본 영문 글꼴(약 15px)과 같은 기준이 되도록 줄인다
            unit = BASE_SIZE_DP / size
        }
        font.setUseIntegerPositions(false)
    }

    /** UI 크기 [value] (기본 글꼴 기준 배율, dp 반영)로 맞춘다. 그리기 직전마다 부른다 */
    fun scale(value: Float) {
        font.data.setScale(UiScale.dp(value) * unit)
    }

    override fun dispose() {
        font.dispose()
    }

    companion object {
        /** scale 1.0 의 글자 크기 (dp). 기본 영문 글꼴과 같은 기준 */
        private const val BASE_SIZE_DP = 15f
        /** 가장 큰 글자 배율 (제목). 이 크기로 만들어 두고 줄여서 쓴다 */
        private const val MAX_SCALE = 3f
        private const val MIN_PX = 24
        /** 한글 글자 수가 많아 텍스처가 너무 커지지 않게 제한 */
        private const val MAX_PX = 72

        /** `assets/fonts/` 의 첫 번째 TTF·OTF (이름순). 없으면 null */
        fun findFontFile(): FileHandle? {
            val dir = Gdx.files.internal(FONT_DIR)
            val files = try {
                dir.list()
            } catch (_: Exception) {
                emptyArray()
            }
            return files
                .filter { val e = it.extension().lowercase(); e == "ttf" || e == "otf" }
                .minByOrNull { it.name() }
        }

        private const val FONT_DIR = "fonts"

        private fun uniqueChars(text: String): String {
            val seen = HashSet<Char>()
            val sb = StringBuilder()
            for (c in text) if (!c.isWhitespace() || c == ' ') if (seen.add(c)) sb.append(c)
            return sb.toString()
        }
    }
}
