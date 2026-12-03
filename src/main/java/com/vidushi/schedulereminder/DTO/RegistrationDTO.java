package com.vidushi.schedulereminder.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationDTO {
    @NotBlank(message = "User name cannot be left blank")
    @Size(min = 4, max = 20, message="name should have least 4 and max 20 characters")
    private String name;
    @Email(message = "Please enter a valid email address")
    @NotBlank(message= "Don't leave email blank")
    private String email;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 64, message="Password should be between 8 and 64 characters")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).*$",message="Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character (@#$%^&+=!).")
    private String password;
}
