package com.projectm.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectm.Logs
import com.projectm.config.GameConfig
import com.projectm.game.GameViewModel
import com.projectm.ui.UiTexts
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/**
 * 화면 위쪽 알림 (명세서 14.2, 8.5). 상자 보상 문구를 2초 보여 준 뒤 지운다.
 *
 * 코루틴 ③ (명세서 5.1): 키는 알림 번호([GameViewModel.noticeSeq]).
 * - 2초 뒤 정상 완료되면 `done` 로그를 남기고 알림을 지운다
 * - 2초 안에 새 알림이 오면 키가 바뀌어 이전 코루틴은 취소되고(`cancelled`), 새 코루틴이 시작된다
 * - 게임 화면이 화면에서 빠져도(컴포지션 이탈) 취소된다
 * 게임이 멈춰 있어도(일시정지·레벨업) 알림 시간은 계속 흐른다. 화면 알림이라 게임 시간과 무관하다고 보았다.
 */
@Composable
fun NoticeBanner(vm: GameViewModel) {
    val seq = vm.noticeSeq
    val notice = vm.notice

    LaunchedEffect(seq) {
        if (notice == null) return@LaunchedEffect
        val id = vm.nextNoticeId()
        Logs.coro("[notice#$id] start seq=$seq text=${UiTexts.noticeText(notice)}")
        try {
            delay(GameConfig.CHEST_NOTICE_MS)
            vm.clearNotice(seq)
            Logs.coro("[notice#$id] done")
        } catch (e: CancellationException) {
            Logs.coro("[notice#$id] cancelled")
            throw e // 취소 예외는 반드시 다시 던진다
        }
    }

    if (notice != null) {
        Box(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Text(
                UiTexts.noticeText(notice),
                color = Color.White,
                fontSize = 20.sp,
                modifier = Modifier
                    .padding(top = NOTICE_TOP_DP.dp)
                    .background(Color(0xAA000000), RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}

/** 시간 표시 아래로 내리는 간격 (dp) */
private const val NOTICE_TOP_DP = 56f
