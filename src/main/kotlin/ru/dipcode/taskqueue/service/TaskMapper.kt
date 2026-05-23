package ru.dipcode.taskqueue.service

import ru.dipcode.taskqueue.api.TaskResponse
import ru.dipcode.taskqueue.domain.FileTask

fun FileTask.toResponse(): TaskResponse =
    TaskResponse(
        id = requireNotNull(id),
        filePath = filePath,
        type = type,
        priority = priority,
        status = status,
        attempts = attempts,
        maxAttempts = maxAttempts,
        cancelRequested = cancelRequested,
        metadata = metadata,
        result = result,
        errorMessage = errorMessage,
        createdAt = createdAt,
        updatedAt = updatedAt,
        startedAt = startedAt,
        finishedAt = finishedAt,
    )
