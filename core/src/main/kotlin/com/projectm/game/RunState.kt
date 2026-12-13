package com.projectm.game

/** 한 판의 기록. 결과 화면·일시정지 창에 쓴다. */
class RunState {
    var kills = 0
    /** 이번 판에서 모은 소울. 판이 끝나면 보유 소울에 더한다 (8단계) */
    var souls = 0
}
