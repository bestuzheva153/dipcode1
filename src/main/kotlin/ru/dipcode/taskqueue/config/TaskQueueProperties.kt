package ru.dipcode.taskqueue.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "app.task-queue")
data class TaskQueueProperties(
    val maxConcurrentTasks: Int = 2,
    val maxAttempts: Int = 3,
    val processingDelay: Duration = Duration.ofSeconds(2),
    val stuckTimeout: Duration = Duration.ofMinutes(10),
    val schedulerEnabled: Boolean = true,
)
