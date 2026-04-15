// TagDto.java
package ru.ssau.todo.entity.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class TagDto {
    private Long id;
    private String name;
    private String color;
    private LocalDateTime createdAt;
}