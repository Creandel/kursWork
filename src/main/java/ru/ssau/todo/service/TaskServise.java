package ru.ssau.todo.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.todo.entity.*;
import ru.ssau.todo.entity.dto.*;
import ru.ssau.todo.exception.*;
import ru.ssau.todo.repository.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TaskServise {   // опечатка в имени класса: TaskService, но оставлю как у вас

    private final int DELETE_TIME = 5;

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final AttachmentRepository attachmentRepository;
    private final TaskTagRepository taskTagRepository;

    private TaskDto toDto(Task task) {
        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDeadline(task.getDeadline());
        dto.setEstimatedHours(task.getEstimatedHours());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());
        dto.setProjectId(task.getProject().getId());
        dto.setCreatedBy(task.getCreatedBy().getId());
        dto.setAssigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null);
        return dto;
    }

    private LocalDateTime getNow() {
        return LocalDateTime.now().withNano(0);
    }

    @Transactional
    public TaskDto createTask(TaskDto dto, long creatorId) {
        Project project = projectRepository.findById(dto.getProjectId()).orElse(null);
        if (project == null) throw new ProjectNotFoundException();

        User createdBy = userRepository.findById(creatorId).orElse(null);
        if (createdBy == null) throw new UserNotFoundException();

        User assignee = null;
        if (dto.getAssigneeId() != null) {
            assignee = userRepository.findById(dto.getAssigneeId()).orElse(null);
            if (assignee == null) throw new UserNotFoundException();
        }

        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setProject(project);
        task.setStatus(dto.getStatus() != null ? dto.getStatus() : TaskStatus.OPEN);
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : TaskPriority.MEDIUM);
        task.setCreatedBy(createdBy);
        task.setAssignee(assignee);
        task.setDeadline(dto.getDeadline());
        task.setEstimatedHours(dto.getEstimatedHours());
        task.setCreatedAt(getNow());
        task.setUpdatedAt(getNow());

        Task saved = taskRepository.save(task);
        return toDto(saved);
    }

    @Transactional
    public void updateTask(TaskDto taskDto) {
        Task task = taskRepository.findById(taskDto.getId()).orElse(null);
        if (task == null) throw new TaskNotFoundException();

        task.setTitle(taskDto.getTitle());
        task.setStatus(taskDto.getStatus());
        // если нужно обновлять и другие поля, добавьте их здесь
        taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(long id) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) throw new TaskNotFoundException();

        LocalDateTime created = task.getCreatedAt();
        if (ChronoUnit.MINUTES.between(created, getNow()) > DELETE_TIME) {
            commentRepository.deleteByTask(task);
            attachmentRepository.deleteByTask(task);
            taskTagRepository.deleteByTask(task);
            taskRepository.delete(task);
        } else {
            throw new DeleteException();
        }
    }

    public List<TaskDto> findAll(LocalDateTime from, LocalDateTime to, long userId) {
        List<Task> tasks = taskRepository.findAll(from, to, userId);
        return tasks.stream().map(this::toDto).collect(Collectors.toList());
    }

    public TaskDto findById(long id) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) throw new TaskNotFoundException();
        return toDto(task);
    }

    public List<TaskDto> findByProject(long projectId) {
        return taskRepository.findByProjectId(projectId).stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<TaskDto> findByAssignee(long assigneeId) {
        return taskRepository.findByAssigneeId(assigneeId).stream().map(this::toDto).collect(Collectors.toList());
    }

    // можно удалить, если не используется
    public long countActiveTasksByUserId(long userId) {
        return taskRepository.countActiveTasksByUserId(userId);
    }
}