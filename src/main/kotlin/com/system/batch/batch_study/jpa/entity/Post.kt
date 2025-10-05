package com.system.batch.batch_study.jpa.entity

import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.NamedQuery
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import org.hibernate.annotations.BatchSize
import java.time.LocalDateTime

@Entity
@Table(name = "posts")
@NamedQuery(
    name = "Post.findByReportsReportedAtBetween",
    query = "select p from Post p join fetch p.reports r where r.reportedAt >= :startDateTime and r.reportedAt < :endDateTime"
)
class Post(
    var title: String,
    var content: String,
    var writer: String,

    var blockedAt: LocalDateTime,

    @OneToMany(mappedBy = "post", fetch = FetchType.EAGER)
    @BatchSize(size = 5)
    val reports: List<Report> = listOf()
) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
