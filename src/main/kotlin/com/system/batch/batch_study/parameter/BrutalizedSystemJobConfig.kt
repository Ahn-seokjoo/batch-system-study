package com.system.batch.batch_study.parameter

import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.StepContribution
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.repository.JobRepository
import org.springframework.batch.core.scope.context.ChunkContext
import org.springframework.batch.core.step.builder.StepBuilder
import org.springframework.batch.core.step.tasklet.Tasklet
import org.springframework.batch.repeat.RepeatStatus
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager

@Configuration
class BrutalizedSystemJobConfig(
    private val jobRepository: JobRepository,
    private val transactionManager: PlatformTransactionManager,
) {
    @Bean
    fun brutalizedSystemJob(): Job {
        return JobBuilder("brutalizedSystemJob", jobRepository)
            .start(brutalizedSystemStep())
            .build()
    }

    @Bean
    fun brutalizedSystemStep(): Step {
        return StepBuilder("brutalizedSystemStep", jobRepository)
            .tasklet(Tasklet { contribution: StepContribution?, chunkContext: ChunkContext? ->
                println("KILL-9 FINAL TERMINATOR :: SYSTEM INITIALIZATION")
                println("╔══════════════════════════════════════╗")
                println("║          OPERATION BRUTALIZED        ║")
                println("╚══════════════════════════════════════╝")
                println("   .-'      `-.")
                println("  /            \\")
                println(" |              |")
                println(" |,  .-.  .-.  ,|")
                println(" | )(_o/  \\o_)( |")
                println(" |/     /\\     \\|")
                println(" (_     ^^     _)")
                println("  \\__|IIIIII|__/")
                println("   | \\IIIIII/ |")
                println("   \\          /")
                println("    `--------`")
                println("[KILL-9 CREED PROTOCOL ACTIVATED]")
                println("kill9@terminator:~$ LGTM (Looks Gone To Me)")
                println("kill9@terminator:~$ TO FIX A BUG, KILL THE PROCESS")
                RepeatStatus.FINISHED
            }, transactionManager)
            .build()
    }
}
