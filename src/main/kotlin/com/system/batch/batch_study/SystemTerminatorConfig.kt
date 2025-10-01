package com.system.batch.batch_study

import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.configuration.annotation.StepScope
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.repository.JobRepository
import org.springframework.batch.core.step.builder.StepBuilder
import org.springframework.batch.core.step.tasklet.Tasklet
import org.springframework.batch.repeat.RepeatStatus
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager

@Configuration
class SystemTerminatorConfig {
    @Bean
    fun processTerminatorJob(jobRepository: JobRepository, terminationStep: Step): Job {
        return JobBuilder("processTerminatorJob", jobRepository)
            .start(terminationStep)
            .build()
    }

    @Bean
    fun terminationStep(
        jobRepository: JobRepository,
        transactionManager: PlatformTransactionManager,
        terminatorTasklet: Tasklet
    ): Step {
        return StepBuilder("terminationStep", jobRepository)
            .tasklet(terminatorTasklet, transactionManager)
            .build()
    }

    @Bean
    @StepScope
    fun terminatorTasklet(
        @Value("#{jobParameters['terminatorId']}") terminatorId: String,
        @Value("#{jobParameters['targetCount']}") targetCount: Int,
    ): Tasklet {
        return Tasklet { contribution, chunkContext ->
            println(" 시스템 종결자 정보 :")
            println("ID: $terminatorId")
            println("제거 대상 수 : $targetCount")
            println(" 작전 개시 $terminatorId")
            println(" $targetCount 프로세스 종료 시작 ")

            for (i in targetCount downTo 1) {
                println(" 프로세스 $i 종료 완료 !")
            }
            println(" 모든 프로세스 종료 완료 되었습니다.")
            RepeatStatus.FINISHED
        }
    }
}
