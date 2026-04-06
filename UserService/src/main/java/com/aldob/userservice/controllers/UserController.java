package com.aldob.userservice.controllers;

import com.aldob.userservice.dtos.ApiResponse;
import com.aldob.userservice.dtos.UserDto;
import com.aldob.userservice.dtos.PagedResponse;
import com.aldob.userservice.services.UsersService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
public class UserController {

    private final UsersService usersService;

    @GetMapping("/v1/users")
    public ResponseEntity<ApiResponse<PagedResponse<UserDto>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        PagedResponse<UserDto> pagedUsers = usersService.getUsers(pageable);
        return ResponseEntity.ok(
                ApiResponse.success(pagedUsers, "Usuarios obtenidos correctamente", 200)
        );
    }

    @GetMapping("/v1/users/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable long id) {
        return usersService.getUserById(id)
                .map(user -> ResponseEntity.ok(
                        ApiResponse.success(user, "Usuario encontrado correctamente", 200)
                ))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Usuario no encontrado", 404))
                );
    }

    @GetMapping("/v1/users/email/{email}")
    public ResponseEntity<ApiResponse<UserDto>> getUserByEmail(@PathVariable String email) {
        return usersService.getUserByEmail(email)
                .map(user -> ResponseEntity.ok(
                        ApiResponse.success(user, "Usuario encontrado correctamente", 200)
                ))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Usuario no encontrado", 404))
                );
    }

}
