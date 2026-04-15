package ru.ssau.todo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.*;
import ru.ssau.todo.entity.dto.TaskDto;
import ru.ssau.todo.exception.ProjectNotFoundException;
import ru.ssau.todo.exception.TaskNotFoundException;
import ru.ssau.todo.exception.UserNotFoundException;
import ru.ssau.todo.repository.ProjectRepository;
import ru.ssau.todo.repository.TaskRepository;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    // ========== Mappers ==========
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

    private Task updateEntityFromDto(Task task, TaskDto dto) {
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        if (dto.getStatus() != null) task.setStatus(dto.getStatus());
        if (dto.getPriority() != null) task.setPriority(dto.getPriority());
        task.setDeadline(dto.getDeadline());
        task.setEstimatedHours(dto.getEstimatedHours());
        return task;
    }

    // ========== Endpoints ==========

    // 1. Получить задачи пользователя с фильтрацией по диапазону created_at (как в примере)
    @GetMapping
    public ResponseEntity<List<TaskDto>> getTasks(
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Authentication auth) {

        User currentUser = userRepository.findByUsername(auth.getName());
//        User currentUser = userRepository.findByUsername("user");
        if (currentUser == null) throw new UserNotFoundException();

        if (from == null) from = LocalDateTime.of(1970, 1, 1, 0, 0);
        if (to == null) to = LocalDateTime.of(3970, 1, 1, 0, 0);

        // Используем нативный запрос из TaskRepository.findAll (но он требует userId)
        List<Task> tasks = taskRepository.findAll(from, to, currentUser.getId());
        List<TaskDto> dtos = tasks.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // 2. Получить задачу по ID
    @GetMapping("/{id}")
    public ResponseEntity<TaskDto> getTask(@PathVariable Long id, Authentication auth) {
        Task task = taskRepository.findById(id).orElseThrow(TaskNotFoundException::new);
        User currentUser = userRepository.findByUsername(auth.getName());
//        User currentUser = userRepository.findByUsername("user");
        // Проверяем, что задача принадлежит текущему пользователю (createdBy)
        if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(toDto(task));
    }

    // 3. Создать новую задачу (используем TaskCreateDto)
    @PostMapping
    public ResponseEntity<TaskDto> createTask(@RequestBody TaskDto dto, Authentication auth) {
        User currentUser = userRepository.findByUsername(auth.getName());
        if (currentUser == null) throw new UserNotFoundException();

        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(ProjectNotFoundException::new);

        User assignee = null;
        if (dto.getAssigneeId() != null) {
            assignee = userRepository.findById(dto.getAssigneeId())
                    .orElseThrow(UserNotFoundException::new);
        }

        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setProject(project);
        task.setStatus(dto.getStatus() != null ? dto.getStatus() : TaskStatus.OPEN);
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : TaskPriority.MEDIUM);
        task.setCreatedBy(currentUser);
        task.setAssignee(assignee);
        task.setDeadline(dto.getDeadline());
        task.setEstimatedHours(dto.getEstimatedHours());
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        Task saved = taskRepository.save(task);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header("Location", "/tasks/" + saved.getId())
                .body(toDto(saved));
    }

    // 4. Полное обновление задачи (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id,
                                              @RequestBody TaskDto dto,
                                              Authentication auth) {
        Task task = taskRepository.findById(id).orElseThrow(TaskNotFoundException::new);
        User currentUser = userRepository.findByUsername(auth.getName());
//        User currentUser = userRepository.findByUsername("user");

        if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Обновляем проект, если передан другой
        if (dto.getProjectId() != null && !task.getProject().getId().equals(dto.getProjectId())) {
            Project newProject = projectRepository.findById(dto.getProjectId())
                    .orElseThrow(ProjectNotFoundException::new);
            task.setProject(newProject);
        }

        // Обновляем исполнителя
        if (dto.getAssigneeId() != null) {
            User assignee = userRepository.findById(dto.getAssigneeId())
                    .orElseThrow(UserNotFoundException::new);
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }

        updateEntityFromDto(task, dto);
        task.setUpdatedAt(LocalDateTime.now());

        Task updated = taskRepository.save(task);
        return ResponseEntity.ok(toDto(updated));
    }

    // 5. Удаление задачи
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id, Authentication auth) {
        Task task = taskRepository.findById(id).orElseThrow(TaskNotFoundException::new);
        User currentUser = userRepository.findByUsername(auth.getName());
//        User currentUser = userRepository.findByUsername("user");

        if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        taskRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // 6. Подсчёт активных задач (как в примере)
    @GetMapping("/active/count")
    public ResponseEntity<Long> countActiveTasks(Authentication auth) {
//        User currentUser = userRepository.findByUsername("user");
        User currentUser = userRepository.findByUsername(auth.getName());
        long count = taskRepository.countActiveTasksByUserId(currentUser.getId());
        return ResponseEntity.ok(count);
    }
}