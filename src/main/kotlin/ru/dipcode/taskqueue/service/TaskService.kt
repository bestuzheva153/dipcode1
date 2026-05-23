package ru.dipcode.taskqueue.service

import jakarta.persistence.criteria.Predicate
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.dipcode.taskqueue.api.CreateTaskRequest
import ru.dipcode.taskqueue.api.TaskResponse
import ru.dipcode.taskqueue.config.TaskQueueProperties
import ru.dipcode.taskqueue.domain.FileTask
import ru.dipcode.taskqueue.domain.TaskStatus
import ru.dipcode.taskqueue.domain.TaskStatusHistory
import ru.dipcode.taskqueue.domain.TaskType
import ru.dipcode.taskqueue.repository.FileTaskRepository
import ru.dipcode.taskqueue.repository.TaskStatusHistoryRepository
import java.time.Instant
import java.util.UUID

@Service
class TaskService(
    private val tasks: FileTaskRepository,
    private val history: TaskStatusHistoryRepository,
    private val properties: TaskQueueProperties,
) {
    @Transactional
    fun create(request: CreateTaskRequest): TaskResponse {
        val task = tasks.save(
            FileTask(
                filePath = request.filePath,
                type = request.type,
                priority = request.priority,
                metadata = request.metadata,
                maxAttempts = properties.maxAttempts,
            ),
        )
        addHistory(task, TaskStatus.PENDING, "Task created")
        return task.toResponse()
    }

    @Transactional(readOnly = true)
    fun getById(id: UUID): TaskResponse =
        findTask(id).toResponse()

    @Transactional(readOnly = true)
    fun findAll(
        status: TaskStatus?,
        type: TaskType?,
        createdFrom: Instant?,
        createdTo: Instant?,
        pageable: Pageable,
    ): Page<TaskResponse> =
        tasks.findAll(filter(status, type, createdFrom, createdTo), pageable).map { it.toResponse() }

    @Transactional
    fun cancel(id: UUID): TaskResponse {
        val task = findTask(id)
        when (task.status) {
            TaskStatus.PENDING -> transition(task, TaskStatus.CANCELLED, "Task cancelled before processing")
            TaskStatus.RUNNING -> {
                task.cancelRequested = true
                addHistory(task, TaskStatus.RUNNING, "Cancellation requested")
            }
            TaskStatus.COMPLETED, TaskStatus.FAILED, TaskStatus.CANCELLED ->
                throw BadTaskStateException("Task $id cannot be cancelled from ${task.status}")
        }
        return task.toResponse()
    }

    @Transactional
    fun retry(id: UUID): TaskResponse {
        val task = findTask(id)
        if (task.status != TaskStatus.FAILED) {
            throw BadTaskStateException("Only FAILED tasks can be retried")
        }
        task.errorMessage = null
        task.result = null
        task.finishedAt = null
        task.nextRunAt = Instant.now()
        transition(task, TaskStatus.PENDING, "Manual retry requested")
        return task.toResponse()
    }

    fun findTask(id: UUID): FileTask =
        tasks.findById(id).orElseThrow { TaskNotFoundException("Task $id not found") }

    fun addHistory(task: FileTask, status: TaskStatus, message: String? = null) {
        history.save(TaskStatusHistory(task = task, status = status, message = message))
    }

    fun transition(task: FileTask, status: TaskStatus, message: String? = null) {
        task.status = status
        when (status) {
            TaskStatus.RUNNING -> {
                task.startedAt = Instant.now()
                task.finishedAt = null
            }
            TaskStatus.COMPLETED, TaskStatus.FAILED, TaskStatus.CANCELLED -> task.finishedAt = Instant.now()
            TaskStatus.PENDING -> {
                task.startedAt = null
                task.finishedAt = null
                task.cancelRequested = false
            }
        }
        addHistory(task, status, message)
    }

    private fun filter(
        status: TaskStatus?,
        type: TaskType?,
        createdFrom: Instant?,
        createdTo: Instant?,
    ): Specification<FileTask> =
        Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()
            status?.let { predicates += cb.equal(root.get<TaskStatus>("status"), it) }
            type?.let { predicates += cb.equal(root.get<TaskType>("type"), it) }
            createdFrom?.let { predicates += cb.greaterThanOrEqualTo(root.get("createdAt"), it) }
            createdTo?.let { predicates += cb.lessThanOrEqualTo(root.get("createdAt"), it) }
            cb.and(*predicates.toTypedArray())
        }
}

class TaskNotFoundException(message: String) : RuntimeException(message)
class BadTaskStateException(message: String) : RuntimeException(message)
