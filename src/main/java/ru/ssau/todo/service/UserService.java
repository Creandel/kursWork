package ru.ssau.todo.service;

import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.ssau.todo.config.PasswordEncoderConfig;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.UserDto;
import ru.ssau.todo.exception.EmailAlreadyExistsException;
import ru.ssau.todo.exception.*;
import ru.ssau.todo.exception.UserNotFoundException;
import ru.ssau.todo.exception.UsernameAlreadyExistsException;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoderConfig passwordEncoder;

    private UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    private LocalDateTime now() {
        return LocalDateTime.now().withNano(0);
    }

    public List<UserDto> findAll() {
        return userRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public UserDto findById(long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) throw new UserNotFoundException();
        return toDto(user);
    }

    public UserDto findByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) throw new UserNotFoundException();
        return toDto(user);
    }

    public UserDto createUser(UserDto dto) {
        if (userRepository.findByUsername(dto.getUsername()) != null) {
            throw new UsernameAlreadyExistsException();
        }
        if (userRepository.findByEmail(dto.getEmail()) != null) {
            throw new EmailAlreadyExistsException();
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setCreatedAt(now());
        return toDto(userRepository.save(user));
    }

    public UserDto updateUser(long id, UserDto dto) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) throw new UserNotFoundException();

        if (!user.getUsername().equals(dto.getUsername()) && userRepository.findByUsername(dto.getUsername()) != null) {
            throw new UsernameAlreadyExistsException();
        }
        if (!user.getEmail().equals(dto.getEmail()) && userRepository.findByEmail(dto.getEmail()) != null) {
            throw new EmailAlreadyExistsException();
        }

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        return toDto(userRepository.save(user));
    }

    public void deleteUser(long id) {
        if (!userRepository.existsById(id)) throw new UserNotFoundException();
        userRepository.deleteById(id);
    }

    public UserDto registerUser(UserDto dto) {
        // Проверка уникальности username и email
        if (userRepository.findByUsername(dto.getUsername()) != null) {
            throw new UsernameAlreadyExistsException();
        }
        if (userRepository.findByEmail(dto.getEmail()) != null) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.bCryptPasswordEncoder().encode(dto.getPassword()));
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setCreatedAt(LocalDateTime.now());

        User saved = userRepository.save(user);
        return toDto(saved);
    }




}