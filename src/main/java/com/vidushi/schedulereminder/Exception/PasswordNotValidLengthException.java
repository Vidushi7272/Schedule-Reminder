package com.vidushi.schedulereminder.Exception;

public class PasswordNotValidLengthException extends RuntimeException{
    public PasswordNotValidLengthException(String message){
        super(message);
    }
}
