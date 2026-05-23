package ru.dipcode.taskqueue.service

import org.springframework.beans.factory.ObjectProvider
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.dipcode.taskqueue.config.TaskQueueProperties
import ru.dipcode.taskqueue.domain.TaskStatus
import ru.dipcode.taskqueue.repository.FileTaskRepository
import java.time.Instant
import java.util.UUID

@Service
class TaskProcessor(
    private val tasks: FileTaskRepository,
    private val taskService: TaskService,
    private val dispatchService: ObjectProvider<TaskDispatchService>,
    private val properties: TaskQueueProperties,
) {
    @Async("taskProcessorExecutor")
    fun process(taskId: UUID) {
        try {
            Thread.sleep(properties.processingDelay.toMillis())
            complete(taskId)
        } finally {
            dispatchService.ifAvailable { it.dispatch() }
        }
    }

    @Transactional
    fun complete(taskId: UUID) {
        val task = taskService.findTask(taskId)
        if (task.status != TaskStatus.RUNNING) return

        if (task.cancelRequested) {
            taskService.transition(task, TaskStatus.CANCELLED, "Task cancelled during processing")
            return
        }

        runCatching {
            if (task.metadata?.contains("fail=true", ignoreCase = true) == true || task.filePath.contains("fail", ignoreCase = true)) {
                error("Simulated processing error for ${task.filePath}")
            }
            task.result = "Processed ${task.filePath} as ${task.type} at ${Instant.now()}"
            taskService.transition(task, TaskStatus.COMPLETED, "Task completed")
        }.onFailure { ex ->
            task.errorMessage = ex.message
            if (task.attempts < task.maxAttempts) {
                task.nextRunAt = Instant.now().plusSeconds(5L * task.attempts)
                taskService.transition(task, TaskStatus.PENDING, "Task failed, retry scheduled: ${ex.message}")
            } else {
                taskService.transition(task, TaskStatus.FAILED, "Task failed permanently: ${ex.message}")
            }
        }
        tasks.save(task)
    }
}
