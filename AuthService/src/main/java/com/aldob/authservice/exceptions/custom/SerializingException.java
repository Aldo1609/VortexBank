package com.aldob.authservice.exceptions.custom;

public class SerializingException extends RuntimeException{
    public SerializingException(String message, Throwable cause)
    {
        super(message);
    }
}
