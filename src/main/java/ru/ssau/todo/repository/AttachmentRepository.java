// AttachmentRepository.java
package ru.ssau.todo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.ssau.todo.entity.Attachment;
import ru.ssau.todo.entity.Task;
import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByTask(Task task);
    void deleteByTask(Task task);
}