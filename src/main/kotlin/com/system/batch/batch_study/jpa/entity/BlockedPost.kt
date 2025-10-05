package com.system.batch.batch_study.jpa.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.SequenceGenerator
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "blocked_posts")
class BlockedPost(
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "blocked_posts_id_seq")
    @SequenceGenerator(name = "blocked_posts_id_seq", sequenceName = "blocked_posts_id_seq")
    val id: Long = 0,
    @Column(name = "post_id")
    val postId: Long,
    val writer: String,
    val title: String,
    @Column(name = "report_count")
    val reportCount: Int,
    @Column(name = "block_score")
    val blockScore: Double,
    @Column(name = "blocked_at")
    val blockedAt: LocalDateTime,
)
