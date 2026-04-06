package com.aldob.userservice.mappers;

import com.aldob.userservice.dtos.UserCreatedEventDto;
import com.aldob.userservice.dtos.UserDto;
import com.aldob.userservice.entities.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User userCreatedEventDtoToEntity(UserCreatedEventDto eventDto) {
        User user = new User();
        user.setId(eventDto.getId());
        user.setEmail(eventDto.getEmail());
        user.setFullName(eventDto.getFullName());
        return user;
    }

    public UserDto userToDto(User user) {
        if (user == null) return null;

        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        return dto;
    }

}
