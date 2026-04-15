package ru.ssau.todo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.Project;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.ProjectDto;
import ru.ssau.todo.exception.ProjectNotFoundException;
import ru.ssau.todo.exception.UserNotFoundException;
import ru.ssau.todo.repository.ProjectRepository;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    // вспомогательный метод для маппинга
    private ProjectDto toDto(Project project) {
        ProjectDto dto = new ProjectDto();
        dto.setId(project.getId());
        dto.setProjectName(project.getProjectName());
        dto.setDescription(project.getDescription());
        dto.setCreatedAt(project.getCreatedAt());
        return dto;
    }

    @GetMapping
    public ResponseEntity<List<ProjectDto>> getMyProjects(Authentication auth) {
        User currentUser = userRepository.findByUsername(auth.getName());
        List<ProjectDto> projects = projectRepository.findByOwnerId(currentUser.getId())
                .stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectDto> getProject(@PathVariable Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(ProjectNotFoundException::new);
        return ResponseEntity.ok(toDto(project));
    }

    @PostMapping
    public ResponseEntity<ProjectDto> createProject(@RequestBody ProjectDto dto,
                                                    Authentication auth) {
        User owner = userRepository.findByUsername(auth.getName());
//        User owner = userRepository.findByUsername("user");
        if (owner == null) throw new UserNotFoundException();

        Project project = new Project();
        project.setProjectName(dto.getProjectName());
        project.setDescription(dto.getDescription());
        project.setOwner(owner);
        project.setCreatedAt(LocalDateTime.now());

        Project saved = projectRepository.save(project);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header("Location", "/projects/" + saved.getId())
                .body(toDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectDto> updateProject(@PathVariable Long id,
                                                    @RequestBody ProjectDto dto,
                                                    Authentication auth) {
        Project project = projectRepository.findById(id)
                .orElseThrow(ProjectNotFoundException::new);

        User currentUser = userRepository.findByUsername(auth.getName());
//        User currentUser = userRepository.findByUsername("user");
        if (!project.getOwner().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        project.setProjectName(dto.getProjectName());
        project.setDescription(dto.getDescription());
        Project updated = projectRepository.save(project);
        return ResponseEntity.ok(toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id, Authentication auth) {
        Project project = projectRepository.findById(id)
                .orElseThrow(ProjectNotFoundException::new);

        User currentUser = userRepository.findByUsername(auth.getName());
//        User currentUser = userRepository.findByUsername("user");
        if (!project.getOwner().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        projectRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}