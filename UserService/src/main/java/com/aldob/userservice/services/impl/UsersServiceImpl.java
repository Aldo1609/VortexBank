package com.aldob.userservice.services.impl;

import com.aldob.userservice.dtos.UserDto;
import com.aldob.userservice.dtos.PagedResponse;
import com.aldob.userservice.mappers.UserMapper;
import com.aldob.userservice.repositories.UserRepository;
import com.aldob.userservice.services.UsersService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class UsersServiceImpl implements UsersService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;


    @Override
    public PagedResponse<UserDto> getUsers(Pageable pageable) {
        log.info("Obteniendo usuarios paginados - Página: {}, Tamaño: {}", pageable.getPageNumber(), pageable.getPageSize());
        var page = userRepository.findAll(pageable).map(userMapper::userToDto);
        return PagedResponse.fromPage(page);
    }

    @Override
    public Optional<UserDto> getUserById(Long id) {
        log.info("Buscando usuario con ID: {}", id);
        return userRepository.findById(id)
                .map(user -> {
                    UserDto userDto = userMapper.userToDto(user);
                    log.info("Usuario encontrado: {}", userDto.getEmail());
                    return userDto;
                });
    }

    @Override
    public Optional<UserDto> getUserByEmail(String email) {
        log.info("Buscando usuario con email: {}", email);
        return userRepository.findByEmail(email)
                .map(user -> {
                    UserDto userDto = userMapper.userToDto(user);
                    log.info("Usuario encontrado: {}", userDto.getEmail());
                    return userDto;
                });
    }

}
