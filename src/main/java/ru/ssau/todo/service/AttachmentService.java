package ru.ssau.todo.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.ssau.todo.entity.Attachment;
import ru.ssau.todo.entity.Task;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.AttachmentDto;
import ru.ssau.todo.exception.*;
import ru.ssau.todo.repository.AttachmentRepository;
import ru.ssau.todo.repository.TaskRepository;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    private AttachmentDto toDto(Attachment attachment) {
        AttachmentDto dto = new AttachmentDto();
        dto.setId(attachment.getId());
        dto.setFileName(attachment.getFileName());
        dto.setFileUrl(attachment.getFileUrl());
        dto.setFileSize(attachment.getFileSize());
        dto.setContentType(attachment.getContentType());
        dto.setTaskId(attachment.getTask().getId());
        dto.setUploadedBy(attachment.getUploadedBy() != null ? attachment.getUploadedBy().getId() : null);
        dto.setCreatedAt(attachment.getCreatedAt());
        return dto;
    }

    private LocalDateTime now() {
        return LocalDateTime.now().withNano(0);
    }

    public List<AttachmentDto> getAttachmentsForTask(long taskId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) throw new TaskNotFoundException();
        return attachmentRepository.findByTask(task).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public AttachmentDto addAttachment(long taskId, Long uploadedById, String fileName, String fileUrl, Long fileSize, String contentType) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) throw new TaskNotFoundException();

        User uploadedBy = null;
        if (uploadedById != null) {
            uploadedBy = userRepository.findById(uploadedById).orElse(null);
            if (uploadedBy == null) throw new UserNotFoundException();
        }

        Attachment attachment = new Attachment();
        attachment.setTask(task);
        attachment.setFileName(fileName);
        attachment.setFileUrl(fileUrl);
        attachment.setFileSize(fileSize);
        attachment.setContentType(contentType);
        attachment.setUploadedBy(uploadedBy);
        attachment.setCreatedAt(now());
        return toDto(attachmentRepository.save(attachment));
    }

    public void deleteAttachment(long attachmentId) {
        if (!attachmentRepository.existsById(attachmentId)) {
            throw new AttachmentNotFoundException();
        }
        attachmentRepository.deleteById(attachmentId);
    }
}