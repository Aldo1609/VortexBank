package com.aldob.authservice.mappers;

import com.aldob.authservice.dtos.responses.SignUpResponseDto;
import com.aldob.authservice.entities.User;
import org.springframework.stereotype.Component;

@Component
public class UsersMapper {

    public SignUpResponseDto toDTO(User user) {
        SignUpResponseDto signUpResponseDto = new SignUpResponseDto();
        signUpResponseDto.setMessage("User registered successfully");
        signUpResponseDto.setUserId(user.getId());
        return signUpResponseDto;
    }
}
