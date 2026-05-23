package ru.dipcode.taskqueue

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.TestPropertySource
import ru.dipcode.taskqueue.api.CreateTaskRequest
import ru.dipcode.taskqueue.domain.TaskPriority
import ru.dipcode.taskqueue.domain.TaskStatus
import ru.dipcode.taskqueue.domain.TaskType
import ru.dipcode.taskqueue.service.BadTaskStateException
import ru.dipcode.taskqueue.service.TaskService
import kotlin.test.assertFailsWith

@SpringBootTest
@TestPropertySource(
    properties = [
        "spring.datasource.url=jdbc:h2:mem:task-service-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
        "app.task-queue.scheduler-enabled=false",
        "app.task-queue.processing-delay=10ms",
    ],
)
class TaskServiceTest {
    @Autowired
    private lateinit var taskService: TaskService

    @Test
    fun `creates and reads task`() {
        val created = taskService.create(
            CreateTaskRequest(
                filePath = "/files/report.pdf",
                type = TaskType.DOCUMENT,
                priority = TaskPriority.HIGH,
            ),
        )

        val loaded = taskService.getById(created.id)

        assertThat(loaded.filePath).isEqualTo("/files/report.pdf")
        assertThat(loaded.type).isEqualTo(TaskType.DOCUMENT)
        assertThat(loaded.priority).isEqualTo(TaskPriority.HIGH)
        assertThat(loaded.status).isEqualTo(TaskStatus.PENDING)
    }

    @Test
    fun `filters tasks by status and type`() {
        taskService.create(CreateTaskRequest(filePath = "/files/image.png", type = TaskType.IMAGE))

        val page = taskService.findAll(
            status = TaskStatus.PENDING,
            type = TaskType.IMAGE,
            createdFrom = null,
            createdTo = null,
            pageable = PageRequest.of(0, 10),
        )

        assertThat(page.content).anyMatch { it.filePath == "/files/image.png" }
    }

    @Test
    fun `cancels pending task`() {
        val created = taskService.create(CreateTaskRequest(filePath = "/files/to-cancel.txt"))

        val cancelled = taskService.cancel(created.id)

        assertThat(cancelled.status).isEqualTo(TaskStatus.CANCELLED)
        assertFailsWith<BadTaskStateException> {
            taskService.retry(cancelled.id)
        }
    }
}
