package com.aldob.authservice.services;


import com.aldob.authservice.dtos.requests.LoginUserRequestDto;
import com.aldob.authservice.dtos.requests.RegisterUserRequestDto;
import com.aldob.authservice.dtos.UserCreatedEventDto;
import com.aldob.authservice.dtos.responses.SignUpResponseDto;
import com.aldob.authservice.entities.OutboxEvent;
import com.aldob.authservice.entities.User;
import com.aldob.authservice.exceptions.custom.EmailAlreadyExistsException;
import com.aldob.authservice.exceptions.custom.SerializingException;
import com.aldob.authservice.exceptions.custom.UsernameNotFoundException;
import com.aldob.authservice.mappers.UsersMapper;
import com.aldob.authservice.repositories.OutboxRepository;
import com.aldob.authservice.repositories.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UsersMapper usersMapper;
    private final OutboxRepository outboxRepository;

    @Transactional
    public SignUpResponseDto signup(RegisterUserRequestDto input) {

        if (userRepository.existsByEmail(input.getEmail())) {
            throw new EmailAlreadyExistsException(input.getEmail());
        }

        User user = new User();
        user.setFullName(input.getFullName());
        user.setEmail(input.getEmail());
        user.setPassword(passwordEncoder.encode(input.getPassword()));

        User savedUser = userRepository.save(user);

        UserCreatedEventDto event = new UserCreatedEventDto(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFullName()
        );

        OutboxEvent outbox = new OutboxEvent();
        outbox.setId(UUID.randomUUID());
        outbox.setEventType("UserCreated");
        outbox.setPayload(toJson(event));
        outbox.setStatus("PENDING");
        outbox.setCreatedAt(LocalDateTime.now());

        outboxRepository.save(outbox);

        return usersMapper.toDTO(savedUser);
    }

    public User authenticate(LoginUserRequestDto input) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getEmail(),
                        input.getPassword()
                )
        );

        return userRepository.findByEmail(input.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + input.getEmail()));
    }

    private String toJson(Object obj) {
        try {
            return new ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            throw new SerializingException("Error serializing event", e);
        }
    }
}
