package ru.dipcode.taskqueue.repository

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import ru.dipcode.taskqueue.domain.FileTask
import ru.dipcode.taskqueue.domain.TaskStatus
import java.time.Instant
import java.util.UUID

interface FileTaskRepository : JpaRepository<FileTask, UUID>, JpaSpecificationExecutor<FileTask> {
    fun countByStatus(status: TaskStatus): Long

    @Query(
        """
        select t from FileTask t
        where t.status = 'PENDING' and (t.nextRunAt is null or t.nextRunAt <= :now)
        order by
          case t.priority when 'HIGH' then 0 when 'NORMAL' then 1 else 2 end,
          t.createdAt asc
        """,
    )
    fun findReadyToRun(now: Instant, pageable: Pageable): List<FileTask>

    @Modifying
    @Query(
        """
        update FileTask t set t.status = 'PENDING', t.startedAt = null, t.errorMessage = :message
        where t.status = 'RUNNING' and t.startedAt < :threshold
        """,
    )
    fun requeueStuck(threshold: Instant, message: String): Int
}
