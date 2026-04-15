// TagService.java
package ru.ssau.todo.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.ssau.todo.entity.Tag;
import ru.ssau.todo.entity.dto.TagDto;
import ru.ssau.todo.exception.*;
import ru.ssau.todo.repository.TagRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TagService {

    private final TagRepository tagRepository;

    TagDto toDto(Tag tag) {  // public для использования в TaskTagService
        TagDto dto = new TagDto();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        dto.setColor(tag.getColor());
        dto.setCreatedAt(tag.getCreatedAt());
        return dto;
    }

    private LocalDateTime now() {
        return LocalDateTime.now().withNano(0);
    }

    public List<TagDto> findAll() {
        return tagRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public TagDto findById(long id) {
        Tag tag = tagRepository.findById(id).orElse(null);
        if (tag == null) throw new TagNotFoundException();
        return toDto(tag);
    }

    public TagDto findByName(String name) {
        Tag tag = tagRepository.findByName(name).orElse(null);
        if (tag == null) throw new TagNotFoundException();
        return toDto(tag);
    }

    public TagDto createTag(String name, String color) {
        if (tagRepository.existsByName(name)) {
            throw new TagAlreadyExistsException();
        }
        Tag tag = new Tag();
        tag.setName(name);
        tag.setColor(color != null ? color : "#AAAAAA");
        tag.setCreatedAt(now());
        return toDto(tagRepository.save(tag));
    }

    public TagDto updateTag(long id, String newName, String newColor) {
        Tag tag = tagRepository.findById(id).orElse(null);
        if (tag == null) throw new TagNotFoundException();
        if (newName != null && !newName.equals(tag.getName())) {
            if (tagRepository.existsByName(newName)) {
                throw new TagAlreadyExistsException();
            }
            tag.setName(newName);
        }
        if (newColor != null) tag.setColor(newColor);
        return toDto(tagRepository.save(tag));
    }

    public void deleteTag(long id) {
        if (!tagRepository.existsById(id)) throw new TagNotFoundException();
        tagRepository.deleteById(id);
    }
}