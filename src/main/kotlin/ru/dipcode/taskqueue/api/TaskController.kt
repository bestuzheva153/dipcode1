package ru.dipcode.taskqueue.api

import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import ru.dipcode.taskqueue.domain.TaskStatus
import ru.dipcode.taskqueue.domain.TaskType
import ru.dipcode.taskqueue.service.TaskDispatchService
import ru.dipcode.taskqueue.service.TaskService
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/api/tasks")
class TaskController(
    private val taskService: TaskService,
    private val dispatchService: TaskDispatchService,
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateTaskRequest): TaskResponse =
        taskService.create(request)

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): TaskResponse =
        taskService.getById(id)

    @GetMapping
    fun findAll(
        @RequestParam(required = false) status: TaskStatus?,
        @RequestParam(required = false) type: TaskType?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) createdFrom: Instant?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) createdTo: Instant?,
        pageable: Pageable,
    ): Page<TaskResponse> =
        taskService.findAll(status, type, createdFrom, createdTo, pageable)

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID): TaskResponse =
        taskService.cancel(id)

    @PostMapping("/{id}/retry")
    fun retry(@PathVariable id: UUID): TaskResponse =
        taskService.retry(id)

    @PostMapping("/processing/start")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun startProcessing(): ProcessingStartedResponse {
        dispatchService.dispatch()
        return ProcessingStartedResponse(message = "Background processing dispatch requested")
    }
}
