package com.aldob.authservice.services;

import com.aldob.authservice.dtos.requests.LoginUserRequestDto;
import com.aldob.authservice.dtos.requests.RegisterUserRequestDto;
import com.aldob.authservice.dtos.responses.SignUpResponseDto;
import com.aldob.authservice.entities.User;
import com.aldob.authservice.exceptions.custom.EmailAlreadyExistsException;
import com.aldob.authservice.exceptions.custom.UsernameNotFoundException;
import com.aldob.authservice.mappers.OutboxEventMapper;
import com.aldob.authservice.mappers.UsersMapper;
import com.aldob.authservice.repositories.OutboxRepository;
import com.aldob.authservice.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final OutboxRepository outboxRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final UsersMapper usersMapper;
    private final OutboxEventMapper outboxEventMapper;

    @Transactional
    public SignUpResponseDto signup(RegisterUserRequestDto input) {

        if (userRepository.existsByEmail(input.getEmail())) {
            throw new EmailAlreadyExistsException(input.getEmail());
        }

        String encodedPassword = passwordEncoder.encode(input.getPassword());
        User user = usersMapper.toEntity(input, encodedPassword);
        User savedUser = userRepository.save(user);

        outboxRepository.save(outboxEventMapper.userCreated(savedUser));

        return usersMapper.toDto(savedUser);
    }

    public User authenticate(LoginUserRequestDto input) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getEmail(),
                        input.getPassword()
                )
        );

        return userRepository.findByEmail(input.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + input.getEmail()));
    }
}