package ru.dipcode.taskqueue.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.dipcode.taskqueue.domain.TaskStatusHistory
import java.util.UUID

interface TaskStatusHistoryRepository : JpaRepository<TaskStatusHistory, UUID>
