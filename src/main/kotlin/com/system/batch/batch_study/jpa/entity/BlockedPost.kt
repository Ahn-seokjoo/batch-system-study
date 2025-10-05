package com.system.batch.batch_study.jpa.entity

import java.time.LocalDateTime

data class BlockedPost(
    val postId: Long,
    val writer: String,
    val title: String,
    val repeatCount: Int,
    val blockScore: Double,
    val blockedAt: LocalDateTime,
)
