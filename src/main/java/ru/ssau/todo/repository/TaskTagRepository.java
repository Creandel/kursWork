// TaskTagRepository.java
package ru.ssau.todo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.todo.entity.Task;
import ru.ssau.todo.entity.Tag;
import ru.ssau.todo.entity.TaskTag;
import java.util.List;

@Repository
public interface TaskTagRepository extends JpaRepository<TaskTag, Long> {
    List<TaskTag> findByTask(Task task);
    boolean existsByTaskAndTag(Task task, Tag tag);
    void deleteByTaskAndTag(Task task, Tag tag);

    @Modifying
    @Transactional
    @Query("DELETE FROM TaskTag tt WHERE tt.task = :task")
    void deleteByTask(Task task);
}