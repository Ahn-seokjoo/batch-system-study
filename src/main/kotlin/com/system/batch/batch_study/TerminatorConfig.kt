package com.system.batch.batch_study

import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.repository.JobRepository
import org.springframework.batch.core.step.builder.StepBuilder
import org.springframework.batch.core.step.tasklet.Tasklet
import org.springframework.batch.repeat.RepeatStatus
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager

@Configuration
class TerminatorConfig {
    @Bean
    fun terminatorJob(jobRepository: JobRepository, terminationTimeStep: Step): Job {
        return JobBuilder("terminatorJob", jobRepository)
            .start(terminationTimeStep)
            .build()
    }

    @Bean
    fun terminationTimeStep(
        jobRepository: JobRepository,
        transactionManager: PlatformTransactionManager,
        terminatorClassTasklet: Tasklet
    ): Step {
        return StepBuilder("terminationTimeStep", jobRepository)
            .tasklet(terminatorClassTasklet, transactionManager)
            .build()
    }

    @Bean
    fun terminatorClassTasklet(
        infiltrationParams: SystemInfiltrationParameters,
    ): Tasklet {
        return Tasklet { contribution, chunkContext ->
            println("⚔️ 시스템 침투 작전 초기화!")
            println("임무 코드네임: {${infiltrationParams.missionName}}")
            println("보안 레벨: {${infiltrationParams.securityLevel}}")
            println("작전 지휘관: {${infiltrationParams.operationCommander}}")

            // 보안 레벨에 따른 침투 난이도 계산
            val baseInfiltrationTime = 60 // 기본 침투 시간 (분)
            val infiltrationMultiplier = when (infiltrationParams.securityLevel) {
                1 -> 1
                2 -> 2
                3 -> 4
                4 -> 8
                else -> 1
            }

            val totalInfiltrationTime = baseInfiltrationTime * infiltrationMultiplier

            println("💥 시스템 해킹 난이도 분석 중...")
            println("🕒 예상 침투 시간: {$totalInfiltrationTime}분")
            println("🏆 시스템 장악 준비 완료!")
            RepeatStatus.FINISHED
        }
    }
}
