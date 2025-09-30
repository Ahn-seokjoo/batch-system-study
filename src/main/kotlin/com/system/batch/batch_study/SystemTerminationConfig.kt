package com.system.batch.batch_study

import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.repository.JobRepository
import org.springframework.batch.core.step.builder.StepBuilder
import org.springframework.batch.repeat.RepeatStatus
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager
import java.util.concurrent.atomic.AtomicInteger

@Configuration
class SystemTerminationConfig(
    private val jobRepository: JobRepository,
    private val transactionManager: PlatformTransactionManager,
) {
    private val processKilled = AtomicInteger(0)
    private val target = 5

    @Bean
    fun systemTerminationJob(): Job {
        return JobBuilder("systemTerminationSimulationJob", jobRepository)
            .start(enterWorldStep())
            .next(meetNPCStep())
            .next(defeatProcessStep())
            .next(completeQuestStep())
            .build()
    }

    @Bean
    fun enterWorldStep(): Step {
        return StepBuilder("enterWorldStep", jobRepository)
            .tasklet({ contribution, chunkContext ->
                println("termination 시뮬레이션 세계 진입")
                RepeatStatus.FINISHED
            }, transactionManager)
            .build()
    }

    @Bean
    fun meetNPCStep(): Step {
        return StepBuilder("meetNpcStep", jobRepository)
            .tasklet({ contribution, chunkContext ->
                println("시스템 관리자 NPC를 만났습니다.");
                println("첫 번째 미션: 좀비 프로세스 " + target + "개 처형하기");
                RepeatStatus.FINISHED
            }, transactionManager)
            .build()
    }

    @Bean
    fun defeatProcessStep(): Step {
        return StepBuilder("defeatProcessStep", jobRepository)
            .tasklet({ contribution, chunkContext ->
                val terminated = processKilled.incrementAndGet()
                println("좀비 프로세스 처형 완료! (현재 $terminated/$target)");
                if (terminated < target) {
                    RepeatStatus.CONTINUABLE
                } else {
                    RepeatStatus.FINISHED
                }
            }, transactionManager)
            .build()
    }

    @Bean
    fun completeQuestStep(): Step {
        return StepBuilder("completeQuestStep", jobRepository)
            .tasklet({ contribution, chunkContext ->
                println("미션 완료! 좀비 프로세스 " + target + "개 처형 성공!")
                println("보상: kill -9 권한 획득, 시스템 제어 레벨 1 달성")
                RepeatStatus.FINISHED
            }, transactionManager)
            .build()
    }
}
