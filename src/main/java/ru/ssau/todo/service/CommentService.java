package ru.ssau.todo.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.ssau.todo.entity.Comment;
import ru.ssau.todo.entity.Task;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.CommentDto;
import ru.ssau.todo.exception.*;
import ru.ssau.todo.repository.CommentRepository;
import ru.ssau.todo.repository.TaskRepository;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class CommentService {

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

    private LocalDateTime now() {
        return LocalDateTime.now().withNano(0);
    }

    public List<CommentDto> getCommentsForTask(long taskId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) throw new TaskNotFoundException();
        return commentRepository.findByTaskOrderByCreatedAtAsc(task).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CommentDto addComment(long taskId, long userId, String content) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) throw new TaskNotFoundException();
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) throw new UserNotFoundException();

        Comment comment = new Comment();
        comment.setTask(task);
        comment.setUser(user);
        comment.setContent(content);
        comment.setCreatedAt(now());
        comment.setUpdatedAt(now());
        return toDto(commentRepository.save(comment));
    }

    public CommentDto updateComment(long commentId, long userId, String newContent) {
        Comment comment = commentRepository.findById(commentId).orElse(null);
        if (comment == null) throw new CommentNotFoundException();
        if (!comment.getUser().getId().equals(userId)) {
            throw new CommentEditException();
        }
        comment.setContent(newContent);
        comment.setUpdatedAt(now());
        return toDto(commentRepository.save(comment));
    }

    public void deleteComment(long commentId, long userId) {
        Comment comment = commentRepository.findById(commentId).orElse(null);
        if (comment == null) throw new CommentNotFoundException();
        if (!comment.getUser().getId().equals(userId)) {
            throw new CommentEditException();
        }
        commentRepository.delete(comment);
    }
}