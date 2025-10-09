package com.system.batch.batch_study

import com.system.batch.batch_study.test.InfearLearnStudentsBrainWashConfig.InFearLearnStudents
import jakarta.annotation.PostConstruct
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.batch.core.BatchStatus
import org.springframework.batch.core.ExitStatus
import org.springframework.batch.core.Job
import org.springframework.batch.test.JobLauncherTestUtils
import org.springframework.batch.test.context.SpringBatchTest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

@SpringBootTest
@SpringBatchTest
@ActiveProfiles("test")
class InFearLearnStudentBrainWashJobTest @Autowired constructor(
    private val jobLauncherTestUtils: JobLauncherTestUtils,
    private val jdbcTemplate: JdbcTemplate,
    private val inFearLearnStudentsBrainWashJob: Job,
) {

    val students = listOf(
        InFearLearnStudents("스프링 핵심 원*", "세계관 최강자", "MURDER_YOUR_IGNORANCE"),
        InFearLearnStudents(
            "고성* JPA & Hibernate",
            "자바계의 독재자",
            "SLAUGHTER_YOUR_LIMITS"
        ),
        InFearLearnStudents("토*의 스프링 부트", "원조 처형자", "EXECUTE_YOUR_POTENTIAL"),
        InFearLearnStudents("스프링 시큐리티 완전 정*", "무결점 학살자", "TERMINATE_YOUR_EXCUSES"),
        InFearLearnStudents("자바 프로그래밍 입* 강좌 (old ver.)", "InFearLearn", "RESIST_BRAINWASH")
    )

    @PostConstruct
    fun configureJobLauncherTestUtils() {
        jobLauncherTestUtils.job = inFearLearnStudentsBrainWashJob
    }

    @AfterEach
    fun cleanUp() {
        jdbcTemplate.execute("TRUNCATE TABLE infearlearn_students RESTART IDENTITY")
    }

    @Test
    @DisplayName("전체 Job 실행 테스트")
    fun shouldLaunchJobSuccessfully(
        @TempDir tempDir: Path,
    ) {
        insertTestStudents()

        val jobParameters = jobLauncherTestUtils.uniqueJobParametersBuilder
            .addString("filePath", tempDir.toString())
            .toJobParameters()

        val jobExecution = jobLauncherTestUtils.launchJob(jobParameters)

        assertThat(jobExecution.status).isEqualTo(BatchStatus.COMPLETED)
        assertThat(jobExecution.exitStatus).isEqualTo(ExitStatus.COMPLETED)

        val expectedFile = Paths.get("src/test/resources/expected_brainwashed_victims.jsonl")
        val actualFile = tempDir.resolve("brainwashed_victims.jsonl")

        val expectedLines = Files.readAllLines(expectedFile)
        val actualLines = Files.readAllLines(actualFile)

        Assertions.assertLinesMatch(actualLines, expectedLines)
    }

    private fun insertTestStudents() {
        students.forEach { student ->
            jdbcTemplate.update(
                "INSERT INTO infearlearn_students (current_lecture, instructor, persuasion_method) VALUES (?,?,?)",
                student.currentLecture, student.instructor, student.persuasionMethod
            )
        }
    }
}
