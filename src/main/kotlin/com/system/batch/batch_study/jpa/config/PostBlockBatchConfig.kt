package com.system.batch.batch_study.jpa.config

import com.system.batch.batch_study.jpa.chunk.PostBlockProcessor
import com.system.batch.batch_study.jpa.entity.BlockedPost
import com.system.batch.batch_study.jpa.entity.Post
import jakarta.persistence.EntityManagerFactory
import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.configuration.annotation.StepScope
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.repository.JobRepository
import org.springframework.batch.core.step.builder.StepBuilder
import org.springframework.batch.item.ItemWriter
import org.springframework.batch.item.database.JpaPagingItemReader
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 *  ./gradlew bootRun --args="--spring.batch.job.name=postBlockBatchJob startDateTime=2025-10-01T14:30:00,java.time.LocalDateTime endDateTime=2025-10-05T18:00:00,java.time.LocalDateTime"
 */
@Configuration
class PostBlockBatchConfig(
    private val jobRepository: JobRepository,
    private val transactionManager: PlatformTransactionManager,
    private val entityManagerFactory: EntityManagerFactory,
) {

    @Bean
    fun postBlockJob(postBlockStep: Step): Job {
        return JobBuilder("postBlockBatchJob", jobRepository)
            .start(postBlockStep)
            .build()
    }

    @Bean
    fun postBlockStep(
        postBlockReader: JpaPagingItemReader<Post>,
        postBlockProcessor: PostBlockProcessor,
        postBlockWriter: ItemWriter<BlockedPost>,
    ): Step {
        return StepBuilder("postBlockStep", jobRepository)
            .chunk<Post, BlockedPost>(5, transactionManager)
            .reader(postBlockReader)
            .processor(postBlockProcessor)
            .writer(postBlockWriter)
            .build()
    }

    @Bean
    @StepScope
    fun postBlockReader(
        @Value("#{jobParameters['startDateTime']}") startDateTime: LocalDateTime,
        @Value("#{jobParameters['endDateTime']}") endDateTime: LocalDateTime,
    ): JpaPagingItemReader<Post> {
        return JpaPagingItemReaderBuilder<Post>()
            .name("postBlockReader")
            .entityManagerFactory(entityManagerFactory)
            .queryString("""
                SELECT DISTINCT p FROM Post p 
                JOIN p.reports r
                WHERE r.reportedAt >= :startDateTime AND r.reportedAt < :endDateTime
                ORDER BY p.id ASC
            """.trimIndent()
            )
            .parameterValues(
                mapOf(
                    "startDateTime" to startDateTime,
                    "endDateTime" to endDateTime
                )
            )
            .pageSize(5)
            .transacted(false)
            .build()
    }

    @Bean
    fun postBlockItemWriter(): ItemWriter<BlockedPost> {
        return ItemWriter<BlockedPost> { chunk ->
            chunk.items.forEach { blockedPost ->
                println(
                    "💀 TERMINATED: [ID:${blockedPost.postId}}] '{${blockedPost.title}}' by {${blockedPost.writer}} | 신고:{${blockedPost.repeatCount}}건 | 점수:{${
                        String.format(
                            "%.2f",
                            blockedPost.blockScore
                        )
                    }} | kill -9 at {${blockedPost.blockedAt.format(DateTimeFormatter.ofPattern("HH:mm:ss"))}}",
                );
            }
        }
    }
}
