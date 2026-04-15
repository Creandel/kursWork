package ru.ssau.todo.entity.dto;

import lombok.Getter;
import lombok.Setter;
import ru.ssau.todo.entity.TaskPriority;
import ru.ssau.todo.entity.TaskStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class TaskDto {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate deadline;
    private BigDecimal estimatedHours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long projectId;
    private Long createdBy;
    private Long assigneeId;
}