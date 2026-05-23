package ru.dipcode.taskqueue.service

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import ru.dipcode.taskqueue.config.TaskQueueProperties
import ru.dipcode.taskqueue.repository.FileTaskRepository
import java.time.Instant

@Component("stuckTaskScheduler")
class StuckTaskScheduler(
    private val tasks: FileTaskRepository,
    private val dispatchService: TaskDispatchService,
    private val properties: TaskQueueProperties,
) {
    @Scheduled(fixedDelayString = "\${app.task-queue.scheduler-delay:10000}")
    @Transactional
    fun tick() {
        if (!properties.schedulerEnabled) return
        tasks.requeueStuck(
            Instant.now().minus(properties.stuckTimeout),
            "Task was requeued by stuck-task scheduler",
        )
        dispatchService.dispatch()
    }
}
