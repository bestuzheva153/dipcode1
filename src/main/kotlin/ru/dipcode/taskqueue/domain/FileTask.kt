package ru.dipcode.taskqueue.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "file_tasks")
class FileTask(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    @Column(nullable = false)
    var filePath: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var type: TaskType,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var priority: TaskPriority = TaskPriority.NORMAL,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: TaskStatus = TaskStatus.PENDING,

    @Column(nullable = false)
    var attempts: Int = 0,

    @Column(nullable = false)
    var maxAttempts: Int = 3,

    @Column(nullable = false)
    var cancelRequested: Boolean = false,

    @Column(length = 2_000)
    var metadata: String? = null,

    @Column(length = 4_000)
    var result: String? = null,

    @Column(length = 4_000)
    var errorMessage: String? = null,

    var createdAt: Instant? = null,
    var updatedAt: Instant? = null,
    var startedAt: Instant? = null,
    var finishedAt: Instant? = null,
    var nextRunAt: Instant? = null,
) {
    @PrePersist
    fun onCreate() {
        val now = Instant.now()
        createdAt = now
        updatedAt = now
        nextRunAt = nextRunAt ?: now
    }

    @PreUpdate
    fun onUpdate() {
        updatedAt = Instant.now()
    }
}

enum class TaskStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED,
}

enum class TaskType {
    GENERIC,
    IMAGE,
    DOCUMENT,
    VIDEO,
}

enum class TaskPriority {
    LOW,
    NORMAL,
    HIGH,
}
