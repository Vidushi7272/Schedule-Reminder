package com.vidushi.schedulereminder.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequestDTO {
    @Email(message = "Please enter a valid email address")
    @NotBlank(message = "Email cannot be empty")
    String email;

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    @NotBlank(message = "Password cannot be empty")
    String password;
}
