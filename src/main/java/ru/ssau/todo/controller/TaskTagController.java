package ru.ssau.todo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.Tag;
import ru.ssau.todo.entity.Task;
import ru.ssau.todo.entity.TaskTag;
import ru.ssau.todo.entity.dto.TagDto;
import ru.ssau.todo.exception.TagNotFoundException;
import ru.ssau.todo.exception.TaskNotFoundException;
import ru.ssau.todo.repository.TagRepository;
import ru.ssau.todo.repository.TaskRepository;
import ru.ssau.todo.repository.TaskTagRepository;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks/{taskId}/tags")
@RequiredArgsConstructor
public class TaskTagController {

    private final TaskTagRepository taskTagRepository;
    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;

    private TagDto toTagDto(Tag tag) {
        TagDto dto = new TagDto();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        dto.setColor(tag.getColor());
        dto.setCreatedAt(tag.getCreatedAt());
        return dto;
    }

    @GetMapping
    public ResponseEntity<List<TagDto>> getTagsOfTask(@PathVariable Long taskId) {
        Task task = taskRepository.findById(taskId).orElseThrow(TaskNotFoundException::new);
        List<TagDto> tags = taskTagRepository.findByTask(task).stream()
                .map(TaskTag::getTag)
                .map(this::toTagDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tags);
    }

    @PostMapping("/{tagId}")
    public ResponseEntity<Void> addTagToTask(@PathVariable Long taskId, @PathVariable Long tagId) {
        Task task = taskRepository.findById(taskId).orElseThrow(TaskNotFoundException::new);
        Tag tag = tagRepository.findById(tagId).orElseThrow(TagNotFoundException::new);

        if (taskTagRepository.existsByTaskAndTag(task, tag)) {
            return ResponseEntity.status(409).build(); // уже есть
        }

        TaskTag taskTag = new TaskTag();
        taskTag.setTask(task);
        taskTag.setTag(tag);
        taskTagRepository.save(taskTag);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{tagId}")
    public ResponseEntity<Void> removeTagFromTask(@PathVariable Long taskId, @PathVariable Long tagId) {
        Task task = taskRepository.findById(taskId).orElseThrow(TaskNotFoundException::new);
        Tag tag = tagRepository.findById(tagId).orElseThrow(TagNotFoundException::new);

        taskTagRepository.deleteByTaskAndTag(task, tag);
        return ResponseEntity.noContent().build();
    }
}