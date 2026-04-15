package ru.ssau.todo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.Comment;
import ru.ssau.todo.entity.Task;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.CommentDto;
import ru.ssau.todo.exception.CommentEditException;
import ru.ssau.todo.exception.CommentNotFoundException;
import ru.ssau.todo.exception.TaskNotFoundException;
import ru.ssau.todo.exception.UserNotFoundException;
import ru.ssau.todo.repository.CommentRepository;
import ru.ssau.todo.repository.TaskRepository;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    private CommentDto toDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setTaskId(comment.getTask().getId());
        dto.setUserId(comment.getUser().getId());
        dto.setUsername(comment.getUser().getUsername());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());
        return dto;
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<CommentDto>> getCommentsByTask(@PathVariable Long taskId) {
        Task task = taskRepository.findById(taskId).orElseThrow(TaskNotFoundException::new);
        List<CommentDto> comments = commentRepository.findByTaskOrderByCreatedAtAsc(task)
                .stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(comments);
    }

    @PostMapping
    public ResponseEntity<CommentDto> addComment(@RequestBody CommentDto dto,
                                                 Authentication auth) {
        Task task = taskRepository.findById(dto.getTaskId())
                .orElseThrow(TaskNotFoundException::new);
        User user = userRepository.findByUsername(auth.getName());
//        User user = userRepository.findByUsername("user");
        if (user == null) throw new UserNotFoundException();

        Comment comment = new Comment();
        comment.setTask(task);
        comment.setUser(user);
        comment.setContent(dto.getContent());
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());

        Comment saved = commentRepository.save(comment);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header("Location", "/comments/" + saved.getId())
                .body(toDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentDto> updateComment(@PathVariable Long id,
                                                    @RequestBody CommentDto dto,
                                                    Authentication auth) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(CommentNotFoundException::new);
        User currentUser = userRepository.findByUsername(auth.getName());
//        User currentUser = userRepository.findByUsername("user");
        if (!comment.getUser().getId().equals(currentUser.getId())) {
            throw new CommentEditException();
        }
        comment.setContent(dto.getContent());
        comment.setUpdatedAt(LocalDateTime.now());
        Comment updated = commentRepository.save(comment);
        return ResponseEntity.ok(toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id, Authentication auth) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(CommentNotFoundException::new);
        User currentUser = userRepository.findByUsername(auth.getName());
//        User currentUser = userRepository.findByUsername("user");
        if (!comment.getUser().getId().equals(currentUser.getId())) {
            throw new CommentEditException();
        }
        commentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}