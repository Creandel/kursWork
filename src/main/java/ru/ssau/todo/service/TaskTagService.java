// TaskTagService.java
package ru.ssau.todo.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.ssau.todo.entity.Tag;
import ru.ssau.todo.entity.Task;
import ru.ssau.todo.entity.TaskTag;
import ru.ssau.todo.entity.dto.TagDto;
import ru.ssau.todo.exception.*;
import ru.ssau.todo.repository.TaskRepository;
import ru.ssau.todo.repository.TagRepository;
import ru.ssau.todo.repository.TaskTagRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TaskTagService {

    private final TaskTagRepository taskTagRepository;
    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;
    private final TagService tagService;

    public List<TagDto> getTagsForTask(long taskId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) throw new TaskNotFoundException();
        return taskTagRepository.findByTask(task).stream()
                .map(TaskTag::getTag)
                .map(tagService::toDto)
                .collect(Collectors.toList());
    }

    public void addTagToTask(long taskId, long tagId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) throw new TaskNotFoundException();
        Tag tag = tagRepository.findById(tagId).orElse(null);
        if (tag == null) throw new TagNotFoundException();

        if (taskTagRepository.existsByTaskAndTag(task, tag)) {
            throw new TagAlreadyExistsException();
        }
        TaskTag tt = new TaskTag();
        tt.setTask(task);
        tt.setTag(tag);
        taskTagRepository.save(tt);
    }

    public void removeTagFromTask(long taskId, long tagId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null) throw new TaskNotFoundException();
        Tag tag = tagRepository.findById(tagId).orElse(null);
        if (tag == null) throw new TagNotFoundException();
        taskTagRepository.deleteByTaskAndTag(task, tag);
    }
}