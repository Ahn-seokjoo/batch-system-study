package com.system.batch.batch_study.jpa.chunk

import com.system.batch.batch_study.jpa.entity.BlockedPost
import com.system.batch.batch_study.jpa.entity.Post
import com.system.batch.batch_study.jpa.entity.Report
import org.springframework.batch.item.ItemProcessor
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class PostBlockProcessor : ItemProcessor<Post, BlockedPost> {
    override fun process(post: Post): BlockedPost? {
        val blockScore = calculateBlockScore(post.reports)
        if (blockScore >= 7.0) {
            return BlockedPost(
                postId = post.id,
                writer = post.writer,
                title = post.title,
                reportCount = post.reports.size,
                blockScore = blockScore,
                blockedAt = LocalDateTime.now(),
            )
        }
        return null
    }

    /**
     * 계산 로직은 비즈니스 로직으로 알아서 맞춰서 구현하는 느낌으로
     * 0~10 사이의 랜덤한 값을 리턴
     */
    private fun calculateBlockScore(reports: List<Report>): Double {
        return Math.random() * 10
    }
}
