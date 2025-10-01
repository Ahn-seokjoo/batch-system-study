package com.system.batch.batch_study.listener

import org.springframework.batch.core.JobExecution
import org.springframework.batch.core.annotation.AfterJob
import org.springframework.batch.core.annotation.BeforeJob
import org.springframework.stereotype.Component

@Component
class ServerRoomInfiltrationListener {

    @BeforeJob
    fun infiltrateServerRoom(jobExecution: JobExecution) {
        println("판교 서버실 침투 시작. 보안 시스템 무력화중 ㅋㅋ")
    }

    @AfterJob
    fun escapeServerRoom(jobExecution: JobExecution) {
        println("파괴 완료 ㅋㅋ 침투 결과 : ${jobExecution.status}")
    }
}
