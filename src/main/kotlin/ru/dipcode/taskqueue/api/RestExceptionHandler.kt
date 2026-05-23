package ru.dipcode.taskqueue.api

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import ru.dipcode.taskqueue.service.BadTaskStateException
import ru.dipcode.taskqueue.service.TaskNotFoundException

@RestControllerAdvice
class RestExceptionHandler {
    @ExceptionHandler(TaskNotFoundException::class)
    fun notFound(ex: TaskNotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Task not found")

    @ExceptionHandler(BadTaskStateException::class)
    fun badState(ex: BadTaskStateException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message ?: "Invalid task state")

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validation(ex: MethodArgumentNotValidException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.bindingResult.fieldErrors.joinToString { "${it.field}: ${it.defaultMessage}" })
}
