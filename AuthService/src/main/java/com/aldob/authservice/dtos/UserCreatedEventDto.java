package com.aldob.authservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserCreatedEventDto {

    private UUID eventId;
    private Long userId;
    private String email;
    private String fullName;
}
