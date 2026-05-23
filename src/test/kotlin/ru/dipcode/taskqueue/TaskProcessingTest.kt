package ru.dipcode.taskqueue

import org.assertj.core.api.Assertions.assertThat
import org.awaitility.Awaitility.await
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import ru.dipcode.taskqueue.api.CreateTaskRequest
import ru.dipcode.taskqueue.domain.TaskStatus
import ru.dipcode.taskqueue.service.TaskDispatchService
import ru.dipcode.taskqueue.service.TaskService
import java.time.Duration

@SpringBootTest
@TestPropertySource(
    properties = [
        "spring.datasource.url=jdbc:h2:mem:task-processing-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
        "app.task-queue.scheduler-enabled=false",
        "app.task-queue.processing-delay=10ms",
        "app.task-queue.max-attempts=1",
    ],
)
class TaskProcessingTest {
    @Autowired
    private lateinit var taskService: TaskService

    @Autowired
    private lateinit var dispatchService: TaskDispatchService

    @Test
    fun `processes task asynchronously`() {
        val task = taskService.create(CreateTaskRequest(filePath = "/files/input.txt"))

        dispatchService.dispatch()

        await().atMost(Duration.ofSeconds(3)).untilAsserted {
            val loaded = taskService.getById(task.id)
            assertThat(loaded.status).isEqualTo(TaskStatus.COMPLETED)
            assertThat(loaded.result).contains("Processed")
        }
    }

    @Test
    fun `stores processing error`() {
        val task = taskService.create(CreateTaskRequest(filePath = "/files/fail-input.txt"))

        dispatchService.dispatch()

        await().atMost(Duration.ofSeconds(3)).untilAsserted {
            val loaded = taskService.getById(task.id)
            assertThat(loaded.status).isEqualTo(TaskStatus.FAILED)
            assertThat(loaded.errorMessage).contains("Simulated processing error")
        }
    }
}
