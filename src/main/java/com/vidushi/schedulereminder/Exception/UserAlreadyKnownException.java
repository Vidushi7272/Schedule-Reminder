package com.vidushi.schedulereminder.Exception;

public class UserAlreadyKnownException extends RuntimeException {
    public UserAlreadyKnownException(String message){
        super(message);
    }
}
