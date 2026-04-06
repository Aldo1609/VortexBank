package com.aldob.userservice.dtos;

import com.fasterxml.jackson.annotation.JsonAlias;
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

    @JsonAlias("userId")
    private Long id;

    private String email;
    private String fullName;

}
