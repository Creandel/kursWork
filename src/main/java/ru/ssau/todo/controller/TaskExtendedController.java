package ru.ssau.todo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.Task;
import ru.ssau.todo.entity.TaskPriority;
import ru.ssau.todo.entity.TaskStatus;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.TaskDto;
import ru.ssau.todo.entity.dto.TaskPriorityDto;
import ru.ssau.todo.entity.dto.TaskStatusDto;
import ru.ssau.todo.exception.TaskNotFoundException;
import ru.ssau.todo.exception.UserNotFoundException;
import ru.ssau.todo.repository.TaskRepository;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks-extended")
@RequiredArgsConstructor
public class TaskExtendedController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // вспомогательный маппер (можно вынести в отдельный класс)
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

    // фильтрация задач текущего пользователя
    @GetMapping("/filter")
    public ResponseEntity<List<TaskDto>> filterTasks(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadlineFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadlineTo,
            Authentication auth) {

        User currentUser = userRepository.findByUsername("user");
//        User currentUser = userRepository.findByUsername(auth.getName());
        if (currentUser == null) throw new UserNotFoundException();

        List<Task> tasks = taskRepository.findAll(); // получим все, потом фильтруем в коде (для простоты)
        // В реальном проекте лучше написать кастомный запрос в репозитории.
        // Здесь демонстрация логики.

        List<TaskDto> result = tasks.stream()
                .filter(t -> t.getCreatedBy().getId().equals(currentUser.getId()))
                .filter(t -> projectId == null || t.getProject().getId().equals(projectId))
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> priority == null || t.getPriority() == priority)
                .filter(t -> assigneeId == null || (t.getAssignee() != null && t.getAssignee().getId().equals(assigneeId)))
                .filter(t -> deadlineFrom == null || (t.getDeadline() != null && !t.getDeadline().isBefore(deadlineFrom)))
                .filter(t -> deadlineTo == null || (t.getDeadline() != null && !t.getDeadline().isAfter(deadlineTo)))
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskDto> changeStatus(@PathVariable Long id,
                                                @RequestParam TaskStatus newStatus,
                                                Authentication auth) {
        Task task = taskRepository.findById(id).orElseThrow(TaskNotFoundException::new);
        User currentUser = userRepository.findByUsername("user");
//        User currentUser = userRepository.findByUsername(auth.getName());
        if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        task.setStatus(newStatus);
        task.setUpdatedAt(LocalDateTime.now());
        Task saved = taskRepository.save(task);
        return ResponseEntity.ok(toDto(saved));
    }

    @PatchMapping("/{id}/priority")
    public ResponseEntity<TaskDto> changePriority(@PathVariable Long id,
                                                  @RequestParam TaskPriority newPriority,
                                                  Authentication auth) {
        Task task = taskRepository.findById(id).orElseThrow(TaskNotFoundException::new);
        User currentUser = userRepository.findByUsername("user");
//        User currentUser = userRepository.findByUsername(auth.getName());
        if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        task.setPriority(newPriority);
        task.setUpdatedAt(LocalDateTime.now());
        Task saved = taskRepository.save(task);
        return ResponseEntity.ok(toDto(saved));
    }

    @PatchMapping("/{id}/assignee")
    public ResponseEntity<TaskDto> assignTask(@PathVariable Long id,
                                              @RequestParam Long assigneeId,
                                              Authentication auth) {
        Task task = taskRepository.findById(id).orElseThrow(TaskNotFoundException::new);
        User currentUser = userRepository.findByUsername("user");
//        User currentUser = userRepository.findByUsername(auth.getName());
        if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        User assignee = userRepository.findById(assigneeId).orElseThrow(UserNotFoundException::new);
        task.setAssignee(assignee);
        task.setUpdatedAt(LocalDateTime.now());
        Task saved = taskRepository.save(task);
        return ResponseEntity.ok(toDto(saved));
    }

    @GetMapping("/stats/status")
    public ResponseEntity<List<TaskStatusDto>> getStatusStatistics(Authentication auth) {
        User currentUser = userRepository.findByUsername("user");
//        User currentUser = userRepository.findByUsername(auth.getName());
        List<Task> userTasks = taskRepository.findAll().stream()
                .filter(t -> t.getCreatedBy().getId().equals(currentUser.getId()))
                .collect(Collectors.toList());

        Map<TaskStatus, Long> counts = userTasks.stream()
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));

        List<TaskStatusDto> stats = Arrays.stream(TaskStatus.values())
                .map(status -> new TaskStatusDto(status.name(), counts.getOrDefault(status, 0L)))
                .collect(Collectors.toList());

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/stats/priority")
    public ResponseEntity<List<TaskPriorityDto>> getPriorityStatistics(Authentication auth) {
        User currentUser = userRepository.findByUsername("user");
//        User currentUser = userRepository.findByUsername(auth.getName());
        List<Task> userTasks = taskRepository.findAll().stream()
                .filter(t -> t.getCreatedBy().getId().equals(currentUser.getId()))
                .collect(Collectors.toList());

        Map<TaskPriority, Long> counts = userTasks.stream()
                .collect(Collectors.groupingBy(Task::getPriority, Collectors.counting()));

        List<TaskPriorityDto> stats = Arrays.stream(TaskPriority.values())
                .map(priority -> new TaskPriorityDto(priority.name(), counts.getOrDefault(priority, 0L)))
                .collect(Collectors.toList());

        return ResponseEntity.ok(stats);
    }
}