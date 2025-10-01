package com.system.batch.batch_study.listener

import org.springframework.batch.core.ExitStatus
import org.springframework.batch.core.StepExecution
import org.springframework.batch.core.annotation.AfterStep
import org.springframework.batch.core.annotation.BeforeStep

class ServerRackControlListener {
    @BeforeStep
    fun accessServerRack(stepExecution: StepExecution) {
        println("서버 래 접근 시작. 콘센트 찾는중 ㅋㅋ")
    }

    @AfterStep
    fun leaveServerRack(stepExecution: StepExecution): ExitStatus {
        println("서버 코드 뽑아버림 ")
        return ExitStatus("POWER DOWN")
    }
}
