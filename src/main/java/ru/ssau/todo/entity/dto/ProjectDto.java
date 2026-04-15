package ru.ssau.todo.entity.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.time.LocalDateTime;

@Getter
@Setter
public class ProjectDto {
    private Long id;
    private String projectName;
    private String description;
    private LocalDateTime createdAt;
}