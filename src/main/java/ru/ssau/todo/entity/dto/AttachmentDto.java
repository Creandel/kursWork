// AttachmentDto.java
package ru.ssau.todo.entity.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class AttachmentDto {
    private Long id;
    private String fileName;
    private String fileUrl;
    private Long fileSize;
    private String contentType;
    private Long taskId;
    private Long uploadedBy;
    private LocalDateTime createdAt;
}