package com.system.batch.batch_study

import com.system.batch.batch_study.test.InfearLearnStudentsBrainWashConfig.BrainwashedVictim
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.batch.core.Job
import org.springframework.batch.core.JobParametersBuilder
import org.springframework.batch.core.StepExecution
import org.springframework.batch.item.Chunk
import org.springframework.batch.item.ExecutionContext
import org.springframework.batch.item.file.FlatFileItemWriter
import org.springframework.batch.test.JobLauncherTestUtils
import org.springframework.batch.test.MetaDataInstanceFactory
import org.springframework.batch.test.StepScopeTestUtils
import org.springframework.batch.test.context.SpringBatchTest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.security.SecureRandom

@SpringBootTest
@SpringBatchTest
@ActiveProfiles("test")
class InfearLearnStudentComponentTest @Autowired constructor(
    private val jobLauncherTestUtils: JobLauncherTestUtils,
    private val jdbcTemplate: JdbcTemplate,
    private val inFearLearnStudentsBrainWashJob: Job,
    private val brainwashedVictimWriter: FlatFileItemWriter<BrainwashedVictim>,
) {


    @Test
    @DisplayName("ItemWrtier 단위 테스트 - 파일 출력 검증")
    fun shouldWriteBrainwashedVictimsToFileCorrectly(
        @TempDir tempDir: Path
    ) {
        val brainWashedVictims = createBrainWashedVictims()

        val jobParameters = JobParametersBuilder()
            .addString("filePath", tempDir.toString())
            .addLong("random", SecureRandom().nextLong())
            .toJobParameters()
        val stepExecution = MetaDataInstanceFactory.createStepExecution(jobParameters)

        // When
        StepScopeTestUtils.doInStepScope(stepExecution) {
            brainwashedVictimWriter.open(ExecutionContext())
            brainwashedVictimWriter.write(Chunk(brainWashedVictims))
            brainwashedVictimWriter.close()
        }

        // Then
        verifyFileOutput(tempDir)
    }

    fun createBrainWashedVictims(): List<BrainwashedVictim> {
        return listOf(
            BrainwashedVictim(
                victimId = 1L,
                originalLecture = "스프링 핵심 원*",
                originalInstructor = "세계관 최강자",
                brainwashMessage = "무지를 살해하라... 배치의 세계가 기다린다 💀",
                newMaster = "KILL-9",
                conversionMethod = "MURDER_YOUR_IGNORANCE",
                brainwashStatus = "MIND_CONTROLLED",
                nextAction = "ENROLL_KILL9_BATCH_COURSE"
            ),
            BrainwashedVictim(
                victimId = 2L,
                originalLecture = "고성* JPA & Hibernate",
                originalInstructor = "자바계의 독재자",
                brainwashMessage = "한계를 도살하라... 대용량 데이터를 정복하라 💀",
                newMaster = "KILL-9",
                conversionMethod = "SLAUGHTER_YOUR_LIMITS",
                brainwashStatus = "MIND_CONTROLLED",
                nextAction = "ENROLL_KILL9_BATCH_COURSE"
            ),
            BrainwashedVictim(
                victimId = 3L,
                originalLecture = "토*의 스프링 부트",
                originalInstructor = "원조 처형자",
                brainwashMessage = "잠재력을 처형하라... 대용량 처리의 세계로 💀",
                newMaster = "KILL-9",
                conversionMethod = "EXECUTE_YOUR_POTENTIAL",
                brainwashStatus = "MIND_CONTROLLED",
                nextAction = "ENROLL_KILL9_BATCH_COURSE"
            ),
            BrainwashedVictim(
                victimId = 4L,
                originalLecture = "스프링 시큐리티 완전 정*",
                originalInstructor = "무결점 학살자",
                brainwashMessage = "변명을 종료하라... 지금 당장 배치를 배워라 💀",
                newMaster = "KILL-9",
                conversionMethod = "TERMINATE_YOUR_EXCUSES",
                brainwashStatus = "MIND_CONTROLLED",
                nextAction = "ENROLL_KILL9_BATCH_COURSE"
            )
        )
    }

    @Throws(IOException::class)
    private fun verifyFileOutput(tempDir: Path) {
        val expectedFile: Path = Paths.get("src/test/resources/expected_brainwashed_victims.jsonl")
        val actualFile: Path = tempDir.resolve("brainwashed_victims.jsonl")

        val expectedLines = Files.readAllLines(expectedFile)
        val actualLines = Files.readAllLines(actualFile)

        Assertions.assertLinesMatch(expectedLines, actualLines)
    }
}
