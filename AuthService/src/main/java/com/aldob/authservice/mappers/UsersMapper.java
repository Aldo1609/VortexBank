package com.aldob.authservice.mappers;

import com.aldob.authservice.dtos.requests.RegisterUserRequestDto;
import com.aldob.authservice.dtos.responses.SignUpResponseDto;
import com.aldob.authservice.entities.User;
import org.springframework.stereotype.Component;

@Component
public class UsersMapper {

    public SignUpResponseDto toDto(User user) {
        SignUpResponseDto dto = new SignUpResponseDto();
        dto.setMessage("User registered successfully");
        dto.setUserId(user.getId());
        return dto;
    }

    public User toEntity(RegisterUserRequestDto input, String encodedPassword) {
        User user = new User();
        user.setEmail(input.getEmail());
        user.setFullName(input.getFullName());
        user.setPassword(encodedPassword);
        return user;
    }

}