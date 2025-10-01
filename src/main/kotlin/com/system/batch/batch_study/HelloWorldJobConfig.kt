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
class HelloWorldJobConfig {
    @Bean
    fun helloWorldJob(jobRepository: JobRepository, helloWorldStep: Step): Job {
        return JobBuilder("helloWorldJob", jobRepository)
            .start(helloWorldStep)
            .build()
    }

    @Bean
    fun helloWorldStep(
        helloWorldTasklet: Tasklet,
        jobRepository: JobRepository,
        transactionManager: PlatformTransactionManager,
    ): Step {
        return StepBuilder("helloWorldStep", jobRepository)
            .tasklet(helloWorldTasklet, transactionManager)
            .build()
    }

    @Bean
    fun helloWorldTasklet(): Tasklet {
        return Tasklet { contribution, chunkContext ->
            println("System check complete : Executeion chamber ready")
            RepeatStatus.FINISHED
        }
    }
}
