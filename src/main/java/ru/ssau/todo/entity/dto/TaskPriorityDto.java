package ru.ssau.todo.entity.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TaskPriorityDto {
    private String status;
    private long count;
}
