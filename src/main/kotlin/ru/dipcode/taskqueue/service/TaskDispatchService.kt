package ru.dipcode.taskqueue.service

import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.dipcode.taskqueue.config.TaskQueueProperties
import ru.dipcode.taskqueue.domain.TaskStatus
import ru.dipcode.taskqueue.repository.FileTaskRepository
import java.time.Instant

@Service
class TaskDispatchService(
    private val tasks: FileTaskRepository,
    private val taskService: TaskService,
    private val processor: TaskProcessor,
    private val properties: TaskQueueProperties,
) {
    @Transactional
    fun dispatch(): Int {
        val running = tasks.countByStatus(TaskStatus.RUNNING).toInt()
        val capacity = (properties.maxConcurrentTasks - running).coerceAtLeast(0)
        if (capacity == 0) return 0

        val ready = tasks.findReadyToRun(Instant.now(), PageRequest.of(0, capacity))
        ready.forEach { task ->
            task.attempts += 1
            task.errorMessage = null
            taskService.transition(task, TaskStatus.RUNNING, "Task dispatched for processing")
            processor.process(requireNotNull(task.id))
        }
        return ready.size
    }
}
