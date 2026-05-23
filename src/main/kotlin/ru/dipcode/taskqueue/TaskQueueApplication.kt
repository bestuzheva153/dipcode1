package ru.dipcode.taskqueue

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.annotation.EnableScheduling
import ru.dipcode.taskqueue.config.TaskQueueProperties

@EnableAsync
@EnableScheduling
@SpringBootApplication
@EnableConfigurationProperties(TaskQueueProperties::class)
class TaskQueueApplication

fun main(args: Array<String>) {
    runApplication<TaskQueueApplication>(*args)
}
