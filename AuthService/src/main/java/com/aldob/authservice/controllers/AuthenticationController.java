package com.aldob.authservice.controllers;


import com.aldob.authservice.dtos.requests.LoginUserRequestDto;
import com.aldob.authservice.dtos.requests.RegisterUserRequestDto;
import com.aldob.authservice.dtos.responses.LoginResponseDto;
import com.aldob.authservice.dtos.responses.SignUpResponseDto;
import com.aldob.authservice.entities.User;
import com.aldob.authservice.services.AuthenticationService;
import com.aldob.authservice.services.JwtService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/auth")
@RestController
@AllArgsConstructor
public class AuthenticationController {
    
    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    
    @PostMapping("/signup")
    public ResponseEntity<SignUpResponseDto> register(@Valid @RequestBody RegisterUserRequestDto registerUserRequestDto) {
        SignUpResponseDto signUpResponseDto = authenticationService.signup(registerUserRequestDto);
        return ResponseEntity.ok(signUpResponseDto);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> authenticate(@Valid @RequestBody LoginUserRequestDto loginUserRequestDto) {
        User authenticatedUser = authenticationService.authenticate(loginUserRequestDto);
        String jwtToken = jwtService.generateToken(authenticatedUser);
        LoginResponseDto loginResponseDto = new LoginResponseDto(jwtToken, jwtService.getExpirationTime());
        return ResponseEntity.ok(loginResponseDto);
    }
}
