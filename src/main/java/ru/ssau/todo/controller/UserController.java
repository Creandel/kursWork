package ru.ssau.todo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.config.PasswordEncoderConfig;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.UserDto;
import ru.ssau.todo.exception.UserNotFoundException;
import ru.ssau.todo.exception.UsernameAlreadyExistsException;
import ru.ssau.todo.exception.EmailAlreadyExistsException;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users/profile")
@RequiredArgsConstructor
public class UserController {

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

    // 1. Получить свой профиль
    @GetMapping("/me")
    public ResponseEntity<UserDto> getMyProfile(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName());
//        User user = userRepository.findByUsername("user");
        if (user == null) throw new UserNotFoundException();
        return ResponseEntity.ok(toDto(user));
    }

    // 2. Получить профиль любого пользователя по ID
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow(UserNotFoundException::new);
        return ResponseEntity.ok(toDto(user));
    }

    // 3. Получить профиль по username
    @GetMapping("/by-username/{username}")
    public ResponseEntity<UserDto> getUserByUsername(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) throw new UserNotFoundException();
        return ResponseEntity.ok(toDto(user));
    }

    // 4. Получить список всех пользователей (доступно всем аутентифицированным)
    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // 5. Обновить свой профиль
    @PutMapping("/me")
    public ResponseEntity<UserDto> updateMyProfile(@RequestBody UserDto dto,
                                                   Authentication auth) {
        User user = userRepository.findByUsername(auth.getName());
//        User user = userRepository.findByUsername("user");
        if (user == null) throw new UserNotFoundException();

        // Проверка уникальности username (если меняется)
        if (!user.getUsername().equals(dto.getUsername()) &&
                userRepository.findByUsername(dto.getUsername()) != null) {
            throw new UsernameAlreadyExistsException();
        }
        // Проверка уникальности email (если меняется)
        if (!user.getEmail().equals(dto.getEmail()) &&
                userRepository.findByEmail(dto.getEmail()) != null) {
            throw new EmailAlreadyExistsException();
        }

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        // Не обновляем created_at

        User updated = userRepository.save(user);
        return ResponseEntity.ok(toDto(updated));
    }

    // 6. Удалить свой аккаунт
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMyAccount(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName());
//        User user = userRepository.findByUsername("User");
        if (user == null) throw new UserNotFoundException();
        userRepository.deleteById(user.getId());
        return ResponseEntity.noContent().build();
    }

    // 5. РЕГИСТРАЦИЯ НОВОГО ПОЛЬЗОВАТЕЛЯ (добавить этот метод)
    // UserController.java – исправленный метод регистрации
    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser(@RequestBody UserDto dto) {
        if (userRepository.findByUsername(dto.getUsername()) != null) {
            throw new UsernameAlreadyExistsException();
        }
        if (userRepository.findByEmail(dto.getEmail()) != null) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.bCryptPasswordEncoder().encode(dto.getPassword())); // ШИФРУЕМ
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setCreatedAt(LocalDateTime.now());

        User saved = userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }
}