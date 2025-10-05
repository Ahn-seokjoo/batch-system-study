package com.system.batch.batch_study

import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.configuration.annotation.StepScope
import org.springframework.batch.core.converter.JobParametersConverter
import org.springframework.batch.core.converter.JsonJobParametersConverter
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
class TerminatorConfig {

    // @Bean
    // fun jobParametersConverter(): JobParametersConverter {
    //     return JsonJobParametersConverter()
    // }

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
        terminatorTaskletV2: Tasklet
    ): Step {
        return StepBuilder("terminationTimeStep", jobRepository)
            .tasklet(terminatorTaskletV2, transactionManager)
            .build()
    }

    @Bean
    @StepScope
    fun terminatorTaskletV2(
        @Value("#{jobParameters['infiltrationTargets']}") infiltrationTargets: String,
    ): Tasklet {
        return Tasklet { contribution, chunkContext ->
            val targets = infiltrationTargets.split(",")
            println("⚡ 침투 작전 개시")
            println("첫 번째 타겟: {${targets[0]}} 침투 시작")
            println("마지막 타겟: {${targets[1]}} 에서 집결")
            println("🎯 임무 전달 완료")
            RepeatStatus.FINISHED
        }
    }
}
