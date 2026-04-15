// TaskRepository.java (полностью в стиле вашего примера)
package ru.ssau.todo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.ssau.todo.entity.Task;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query(value = "SELECT * FROM tasks WHERE created_at BETWEEN :from AND :to AND created_by = :userId",
            nativeQuery = true)
    List<Task> findAll(LocalDateTime from, LocalDateTime to, long userId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.createdBy.id = :userId AND t.status IN ('OPEN', 'IN_PROGRESS')")
    long countActiveTasksByUserId(long userId);

    // дополнительные удобные методы
    List<Task> findByProjectId(Long projectId);
    List<Task> findByAssigneeId(Long assigneeId);
}