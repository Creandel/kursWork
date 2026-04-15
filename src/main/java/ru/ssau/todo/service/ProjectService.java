package ru.ssau.todo.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.ssau.todo.entity.Project;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.ProjectDto;
import ru.ssau.todo.exception.*;
import ru.ssau.todo.repository.ProjectRepository;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    private ProjectDto toDto(Project project) {
        ProjectDto dto = new ProjectDto();
        dto.setId(project.getId());
        dto.setProjectName(project.getProjectName());
        dto.setDescription(project.getDescription());
        dto.setCreatedAt(project.getCreatedAt());
        return dto;
    }

    private LocalDateTime now() {
        return LocalDateTime.now().withNano(0);
    }

    public List<ProjectDto> findAll() {
        return projectRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public ProjectDto findById(long id) {
        Project project = projectRepository.findById(id).orElse(null);
        if (project == null) throw new ProjectNotFoundException();
        return toDto(project);
    }

    public List<ProjectDto> findByOwner(long ownerId) {
        return projectRepository.findByOwnerId(ownerId).stream().map(this::toDto).collect(Collectors.toList());
    }

    public ProjectDto createProject(ProjectDto dto) {
        User owner = userRepository.findById(dto.getId()).orElse(null);
        if (owner == null) throw new UserNotFoundException();

        Project project = new Project();
        project.setProjectName(dto.getProjectName());
        project.setDescription(dto.getDescription());
        project.setOwner(owner);
        project.setCreatedAt(now());
        return toDto(projectRepository.save(project));
    }

    public ProjectDto updateProject(long id, ProjectDto dto) {
        Project project = projectRepository.findById(id).orElse(null);
        if (project == null) throw new ProjectNotFoundException();

        if (dto.getId() != null && !project.getOwner().getId().equals(dto.getId())) {
            User newOwner = userRepository.findById(dto.getId()).orElse(null);
            if (newOwner == null) throw new UserNotFoundException();
            project.setOwner(newOwner);
        }
        project.setProjectName(dto.getProjectName());
        project.setDescription(dto.getDescription());
        return toDto(projectRepository.save(project));
    }

    public void deleteProject(long id) {
        if (!projectRepository.existsById(id)) throw new ProjectNotFoundException();
        projectRepository.deleteById(id);
    }
}