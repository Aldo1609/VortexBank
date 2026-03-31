package com.aldob.authservice.exceptions.custom;

public class UsernameNotFoundException extends RuntimeException {
    public UsernameNotFoundException(String email) {
        super("Username already exists: " + email);
    }
}
