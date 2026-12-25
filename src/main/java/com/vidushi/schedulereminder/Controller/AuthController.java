
package com.vidushi.schedulereminder.Controller;

import com.vidushi.schedulereminder.DTO.ApiResponse;
import com.vidushi.schedulereminder.DTO.LoginRequestDTO;
import com.vidushi.schedulereminder.DTO.LoginResponseDTO;
import com.vidushi.schedulereminder.DTO.RegistrationDTO;
import com.vidushi.schedulereminder.Exception.InvalidCredentialsException;
import com.vidushi.schedulereminder.Service.AuthService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<ApiResponse<Void>> register(
            @Valid @RequestBody RegistrationDTO user) {

        service.Register(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true, "User registered successfully", null
                ));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO dto)
            throws InvalidCredentialsException {

        LoginResponseDTO response =
                service.login(dto.getEmail(), dto.getPassword());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, "Login successful", response
                )
        );
    }
}
