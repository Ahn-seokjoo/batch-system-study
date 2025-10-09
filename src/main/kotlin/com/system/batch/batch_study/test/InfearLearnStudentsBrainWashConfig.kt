package com.system.batch.batch_study.test

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.StepContribution
import org.springframework.batch.core.configuration.annotation.StepScope
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.listener.CompositeStepExecutionListener
import org.springframework.batch.core.listener.ExecutionContextPromotionListener
import org.springframework.batch.core.repository.JobRepository
import org.springframework.batch.core.scope.context.ChunkContext
import org.springframework.batch.core.step.builder.StepBuilder
import org.springframework.batch.core.step.tasklet.Tasklet
import org.springframework.batch.item.ItemProcessor
import org.springframework.batch.item.database.JdbcPagingItemReader
import org.springframework.batch.item.database.Order
import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder
import org.springframework.batch.item.file.FlatFileItemWriter
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder
import org.springframework.batch.item.file.transform.LineAggregator
import org.springframework.batch.repeat.RepeatStatus
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.io.FileSystemResource
import org.springframework.transaction.PlatformTransactionManager
import java.util.Map
import javax.sql.DataSource

@Configuration
class InfearLearnStudentsBrainWashConfig(
    private val jobRepository: JobRepository,
    private val transactionManager: PlatformTransactionManager,
    private val dataSource: DataSource,
    private val objectMapper: ObjectMapper,
) {

    @Bean
    fun inFearLearnStudentsBrainWashJob(
        inFearLearnStudentsBrainWashStep: Step,
    ): Job {
        return JobBuilder("inFearLearnStudentsBrainWashJob", jobRepository)
            .start(inFearLearnStudentsBrainWashStep)
            .next(brainWashStatisticsStep())
            .build()
    }

    @Bean
    fun inFearLearnStudentsBrainWashStep(
        compositeStepExecutionListener: CompositeStepExecutionListener,
    ): Step {
        return StepBuilder("inFearLearnStudentsBrainWashStep", jobRepository)
            .chunk<InFearLearnStudents?, BrainwashedVictim?>(10, transactionManager)
            .reader(inFearLearnStudentsReader())
            .processor(brainwashProcessor())
            .writer(brainwashedVictimWriter(null))
            .listener(compositeStepExecutionListener)
            .build()
    }

    @Bean
    fun inFearLearnStudentsReader(): JdbcPagingItemReader<InFearLearnStudents> {
        return JdbcPagingItemReaderBuilder<InFearLearnStudents>()
            .name("inFearLearnStudentsReader")
            .dataSource(dataSource)
            .selectClause("SELECT student_id, current_lecture, instructor, persuasion_method")
            .fromClause("FROM infearlearn_students")
            .sortKeys(Map.of<String?, Order?>("student_id", Order.ASCENDING))
            .dataRowMapper(InFearLearnStudents::class.java)
            .pageSize(10)
            .build()
    }

    @Bean
    fun brainwashProcessor(): BrainwashProcessor {
        return BrainwashProcessor()
    }

    @Bean
    @StepScope
    fun brainwashedVictimWriter(
        @Value("#{jobParameters['filePath']}") filePath: String?
    ): FlatFileItemWriter<BrainwashedVictim?> {
        return FlatFileItemWriterBuilder<BrainwashedVictim?>()
            .name("brainwashedVictimWriter")
            .resource(FileSystemResource(filePath + "/brainwashed_victims.jsonl"))
            .lineAggregator(LineAggregator { item: BrainwashedVictim? ->
                try {
                    objectMapper.writeValueAsString(item)
                } catch (e: JsonProcessingException) {
                    throw RuntimeException("Error converting brainwashed victim to JSON", e)
                }
            })
            .build()
    }

    class BrainwashProcessor : ItemProcessor<InFearLearnStudents?, BrainwashedVictim?> {
        override fun process(victim: InFearLearnStudents): BrainwashedVictim? {
            val brainwashMessage = generateBrainwashMessage(victim)

            // 💀 세뇌 실패자는 필터링
            if ("배치 따위 필요없어" == brainwashMessage) {
                println("세뇌 실패: {${victim.currentLecture}} - {${victim.instructor}}")
                return null
            }

            println("세뇌 성공: {${victim.currentLecture}} → {$brainwashMessage}")

            return BrainwashedVictim(
                victimId = victim.studentId,
                originalLecture = victim.currentLecture,
                originalInstructor = victim.instructor,
                brainwashMessage = brainwashMessage,
                newMaster = "KILL-9",
                conversionMethod = victim.persuasionMethod,
                brainwashStatus = "MIND_CONTROLLED",
                nextAction = "ENROLL_KILL9_BATCH_COURSE",
            )
        }

        private fun generateBrainwashMessage(victim: InFearLearnStudents): String {
            return when (victim.persuasionMethod) {
                "MURDER_YOUR_IGNORANCE" -> "무지를 살해하라... 배치의 세계가 기다린다 💀"
                "SLAUGHTER_YOUR_LIMITS" -> "한계를 도살하라... 대용량 데이터를 정복하라 💀"
                "EXECUTE_YOUR_POTENTIAL" -> "잠재력을 처형하라... 대용량 처리의 세계로 💀"
                "TERMINATE_YOUR_EXCUSES" -> "변명을 종료하라... 지금 당장 배치를 배워라 💀"
                else -> "배치 따위 필요없어"
            }
        }
    }

    @Bean
    fun brainWashStatisticsStep(): Step {
        return StepBuilder("brainwashStatisticsStep", jobRepository)
            .tasklet(BrainwashedStatisticsTasklet(), transactionManager)
            .build()
    }

    class BrainwashedStatisticsTasklet : Tasklet {
        override fun execute(
            contribution: StepContribution,
            chunkContext: ChunkContext
        ): RepeatStatus {
            val jobExecution = chunkContext.stepContext.stepExecution.jobExecution
            val jobContext = jobExecution.executionContext

            val victimCount = jobContext.getLong("brainwashedVictimCount", 0L)
            val resistanceCount = jobContext.getLong("brainwashResistanceCount", 0L)
            val totalCount = victimCount + resistanceCount

            val successRate = if (totalCount > 0) victimCount.toDouble() / totalCount * 100 else 0.0

            println("💀 세뇌 작전 통계 💀");
            println("총 대상자: ${totalCount}명");
            println("세뇌 성공: ${victimCount}명");
            println("세뇌 저항: ${resistanceCount}명");
            println("세뇌 성공률: $successRate");

            chunkContext.stepContext.stepExecution.executionContext.putDouble("brainwashSuccessRate", successRate)
            return RepeatStatus.FINISHED
        }
    }

    @Bean
    fun executionContextListener(): ExecutionContextPromotionListener {
        val listener = ExecutionContextPromotionListener()
        listener.setKeys(arrayOf("brainwashedVictimCount", "brainwashResistanceCount"))
        return listener
    }

    @Bean
    fun compositeStepExecutionListener(
        executionContextListener: ExecutionContextPromotionListener,
        brainwashStatisticsListener: BrainWashStatisticsListener,
    ): CompositeStepExecutionListener {
        return CompositeStepExecutionListener().apply {
            setListeners(
                arrayOf(executionContextListener, brainwashStatisticsListener)
            )
        }
    }

    data class InFearLearnStudents(
        val currentLecture: String?,
        val instructor: String?,
        val persuasionMethod: String?,
        val studentId: Long? = null
    )

    data class BrainwashedVictim(
        val victimId: Long? = null,
        val originalLecture: String? = null,
        val originalInstructor: String? = null,
        val brainwashMessage: String? = null,
        val newMaster: String? = null,
        val conversionMethod: String? = null,
        val brainwashStatus: String? = null,
        val nextAction: String? = null,
    )
}
