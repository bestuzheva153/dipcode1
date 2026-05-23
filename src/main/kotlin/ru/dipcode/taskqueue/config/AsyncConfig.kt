package ru.dipcode.taskqueue.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import java.util.concurrent.Executor

@Configuration
class AsyncConfig(
    private val properties: TaskQueueProperties,
) {
    @Bean(name = ["taskProcessorExecutor"])
    fun taskProcessorExecutor(): Executor =
        ThreadPoolTaskExecutor().apply {
            corePoolSize = properties.maxConcurrentTasks
            maxPoolSize = properties.maxConcurrentTasks
            setQueueCapacity(0)
            setThreadNamePrefix("task-processor-")
            initialize()
        }
}
