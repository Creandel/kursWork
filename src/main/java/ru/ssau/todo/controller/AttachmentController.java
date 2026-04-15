package ru.ssau.todo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.Attachment;
import ru.ssau.todo.entity.Task;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.AttachmentDto;
import ru.ssau.todo.exception.AttachmentNotFoundException;
import ru.ssau.todo.exception.TaskNotFoundException;
import ru.ssau.todo.exception.UserNotFoundException;
import ru.ssau.todo.repository.AttachmentRepository;
import ru.ssau.todo.repository.TaskRepository;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/attachments")
@RequiredArgsConstructor
public class AttachmentController {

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

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<AttachmentDto>> getAttachmentsByTask(@PathVariable Long taskId) {
        Task task = taskRepository.findById(taskId).orElseThrow(TaskNotFoundException::new);
        List<AttachmentDto> attachments = attachmentRepository.findByTask(task)
                .stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(attachments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttachmentDto> getAttachmentMetadata(@PathVariable Long id) {
        Attachment attachment = attachmentRepository.findById(id)
                .orElseThrow(AttachmentNotFoundException::new);
        return ResponseEntity.ok(toDto(attachment));
    }

    @PostMapping
    public ResponseEntity<AttachmentDto> createAttachment(@RequestBody AttachmentDto dto,
                                                          Authentication auth) {
        Task task = taskRepository.findById(dto.getTaskId())
                .orElseThrow(TaskNotFoundException::new);
//        User currentUser = userRepository.findByUsername(auth.getName());
        User currentUser = userRepository.findByUsername("user");
        if (currentUser == null) throw new UserNotFoundException();

        Attachment attachment = new Attachment();
        attachment.setTask(task);
        attachment.setFileName(dto.getFileName());
        attachment.setFileUrl(dto.getFileUrl());
        attachment.setFileSize(dto.getFileSize());
        attachment.setContentType(dto.getContentType());
        attachment.setUploadedBy(currentUser);
        attachment.setCreatedAt(LocalDateTime.now());

        Attachment saved = attachmentRepository.save(attachment);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header("Location", "/attachments/" + saved.getId())
                .body(toDto(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttachment(@PathVariable Long id, Authentication auth) {
        Attachment attachment = attachmentRepository.findById(id)
                .orElseThrow(AttachmentNotFoundException::new);
//        User currentUser = userRepository.findByUsername(auth.getName());
        User currentUser = userRepository.findByUsername("user");
        // разрешаем удалять только тому, кто загрузил, или создателю задачи (упрощённо – загрузившему)
        if (!attachment.getUploadedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        attachmentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}