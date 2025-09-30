package com.system.batch.batch_study

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import kotlin.system.exitProcess

@SpringBootApplication
class BatchStudyApplication

fun main(args: Array<String>) {
    val context = SpringApplication.run(BatchStudyApplication::class.java, *args)
    val exitCode = SpringApplication.exit(context)
    exitProcess(exitCode) // 실행 후 프로세스 종료
}
