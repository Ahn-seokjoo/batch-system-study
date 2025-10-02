package com.system.batch.batch_study

import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.repository.JobRepository
import org.springframework.batch.core.step.builder.StepBuilder
import org.springframework.batch.item.ItemWriter
import org.springframework.batch.item.database.JdbcPagingItemReader
import org.springframework.batch.item.database.Order
import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager
import java.time.LocalDateTime
import javax.sql.DataSource

@Configuration
class VictimRecordConfig {

    @Bean
    fun processVictimJob(jobRepository: JobRepository, processVictimStep: Step): Job {
        return JobBuilder("victimRecordJob", jobRepository)
            .start(processVictimStep)
            .build()
    }

    @Bean
    fun processVictimStep(
        jobRepository: JobRepository,
        transactionManager: PlatformTransactionManager,
        terminatedVictimReader: JdbcPagingItemReader<Victim>,
        victimWriter: ItemWriter<Victim>,
    ): Step {
        return StepBuilder("victimRecordStep", jobRepository)
            .chunk<Victim, Victim>(5, transactionManager)
            .reader(terminatedVictimReader)
            .writer(victimWriter)
            .build()
    }

    @Bean
    fun terminatedVictimReader(dataSource: DataSource): JdbcPagingItemReader<Victim> {
        return JdbcPagingItemReaderBuilder<Victim>()
            .name("terminatedVictimReader")
            .dataSource(dataSource)
            .pageSize(5)
            .selectClause("SELECT id, name, process_id, terminated_at, status")
            .fromClause("FROM victims")
            .whereClause("WHERE status = :status AND terminated_at <= :terminatedAt")
            .sortKeys(mapOf("id" to Order.ASCENDING))
            .parameterValues(mapOf(
                "status" to "TERMINATED",
                "terminatedAt" to LocalDateTime.now(),
            ))
            .dataRowMapper(Victim::class.java)
            .build()
    }

    @Bean
    fun victimWriter(): ItemWriter<Victim> {
        return ItemWriter { items ->
            items.forEach {
                println("victim $it")
            }
        }
    }

    data class Victim(
        private val id: Long,
        private val name: String,
        private val processId: String,
        private val terminatedAt: LocalDateTime,
        private val status: String,
    )
}
