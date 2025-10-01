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
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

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
        terminatorTimeTasklet: Tasklet
    ): Step {
        return StepBuilder("terminationTimeStep", jobRepository)
            .tasklet(terminatorTimeTasklet, transactionManager)
            .build()
    }

    @Bean
    @StepScope
    fun terminatorTimeTasklet(
        @Value("#{jobParameters['executionDate']}") executionDate: LocalDate,
        @Value("#{jobParameters['startTime']}") startTime: LocalDateTime,
    ): Tasklet {
        return Tasklet { contribution, chunkContext ->
            println(" 시스템 처형 정보 :")
            println("처형 예정일: ${executionDate.format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일"))}")
            println("작전 개시 시각 : ${startTime.format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH시 mm분 ss초"))}")
            println(" 작전 개시  $executionDate")
            println(" 작전 시작 시각 : $startTime")

            for (i in 1L..3L) {
                val now = startTime.plusHours(i)
                println("경과시간 $i, now is ${now.format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH시 mm분 ss초"))}")
            }
            println(" 모든 프로세스 종료 완료 되었습니다.")
            RepeatStatus.FINISHED
        }
    }
}
