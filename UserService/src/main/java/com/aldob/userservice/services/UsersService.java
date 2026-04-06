package com.aldob.userservice.services;

import com.aldob.userservice.dtos.UserDto;
import com.aldob.userservice.dtos.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UsersService {

    Optional<UserDto> getUserById(Long id);

    Optional<UserDto> getUserByEmail(String email);

    PagedResponse<UserDto> getUsers(Pageable pageable);

}
