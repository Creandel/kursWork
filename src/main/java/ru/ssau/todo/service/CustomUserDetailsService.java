package ru.ssau.todo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.ssau.todo.config.PasswordEncoderConfig;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.UserDto;
import ru.ssau.todo.exception.EmailAlreadyExistsException;
import ru.ssau.todo.exception.UsernameAlreadyExistsException;
import ru.ssau.todo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoderConfig passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())   // пароль уже зашифрован в БД
                .authorities(Collections.emptyList())
                .build();
    }

    public UserDto registerUser(UserDto dto) {
        if (userRepository.findByUsername(dto.getUsername()) != null)
            throw new UsernameAlreadyExistsException();
        if (userRepository.findByEmail(dto.getEmail()) != null)
            throw new EmailAlreadyExistsException();

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.bCryptPasswordEncoder().encode(dto.getPassword()));
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setCreatedAt(LocalDateTime.now().withNano(0));
        User saved = userRepository.save(user);
        return toDto(saved);
    }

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
}