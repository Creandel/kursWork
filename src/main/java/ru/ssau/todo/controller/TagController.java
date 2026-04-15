package ru.ssau.todo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.Tag;
import ru.ssau.todo.entity.dto.TagDto;
import ru.ssau.todo.exception.TagAlreadyExistsException;
import ru.ssau.todo.exception.TagNotFoundException;
import ru.ssau.todo.repository.TagRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagRepository tagRepository;

    private TagDto toDto(Tag tag) {
        TagDto dto = new TagDto();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        dto.setColor(tag.getColor());
        dto.setCreatedAt(tag.getCreatedAt());
        return dto;
    }

    @GetMapping
    public ResponseEntity<List<TagDto>> getAllTags() {
        List<TagDto> tags = tagRepository.findAll().stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(tags);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagDto> getTag(@PathVariable Long id) {
        Tag tag = tagRepository.findById(id).orElseThrow(TagNotFoundException::new);
        return ResponseEntity.ok(toDto(tag));
    }

    @PostMapping
    public ResponseEntity<TagDto> createTag(@RequestBody TagDto dto) {
        if (tagRepository.existsByName(dto.getName())) {
            throw new TagAlreadyExistsException();
        }
        Tag tag = new Tag();
        tag.setName(dto.getName());
        tag.setColor(dto.getColor() != null ? dto.getColor() : "#AAAAAA");
        tag.setCreatedAt(LocalDateTime.now());
        Tag saved = tagRepository.save(tag);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header("Location", "/tags/" + saved.getId())
                .body(toDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagDto> updateTag(@PathVariable Long id, @RequestBody TagDto dto) {
        Tag tag = tagRepository.findById(id).orElseThrow(TagNotFoundException::new);
        if (!tag.getName().equals(dto.getName()) && tagRepository.existsByName(dto.getName())) {
            throw new TagAlreadyExistsException();
        }
        tag.setName(dto.getName());
        tag.setColor(dto.getColor());
        Tag updated = tagRepository.save(tag);
        return ResponseEntity.ok(toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        if (!tagRepository.existsById(id)) throw new TagNotFoundException();
        tagRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}