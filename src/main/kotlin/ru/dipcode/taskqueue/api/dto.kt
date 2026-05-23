package ru.dipcode.taskqueue.api

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import ru.dipcode.taskqueue.domain.TaskPriority
import ru.dipcode.taskqueue.domain.TaskStatus
import ru.dipcode.taskqueue.domain.TaskType
import java.time.Instant
import java.util.UUID

data class CreateTaskRequest(
    @field:NotBlank
    @field:Size(max = 1_000)
    val filePath: String,
    val type: TaskType = TaskType.GENERIC,
    val priority: TaskPriority = TaskPriority.NORMAL,
    @field:Size(max = 2_000)
    val metadata: String? = null,
)

data class TaskResponse(
    val id: UUID,
    val filePath: String,
    val type: TaskType,
    val priority: TaskPriority,
    val status: TaskStatus,
    val attempts: Int,
    val maxAttempts: Int,
    val cancelRequested: Boolean,
    val metadata: String?,
    val result: String?,
    val errorMessage: String?,
    val createdAt: Instant?,
    val updatedAt: Instant?,
    val startedAt: Instant?,
    val finishedAt: Instant?,
)

data class ProcessingStartedResponse(
    val accepted: Boolean = true,
    val message: String,
)
