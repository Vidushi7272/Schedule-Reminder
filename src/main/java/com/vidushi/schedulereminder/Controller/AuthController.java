package com.vidushi.schedulereminder.Controller;

import com.vidushi.schedulereminder.DTO.LoginRequestDTO;
import com.vidushi.schedulereminder.DTO.LoginResponseDTO;
import com.vidushi.schedulereminder.DTO.RegistrationDTO;
import com.vidushi.schedulereminder.Exception.InvalidCredentialsException;
import com.vidushi.schedulereminder.Service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service){
        this.service=service;
    }
    @PostMapping("auth/register")
    public void Register(@Valid @RequestBody RegistrationDTO user){
        service.Register(user);
    }
    @PostMapping("auth/login")
    public LoginResponseDTO Login(@Valid @RequestBody LoginRequestDTO dto) throws InvalidCredentialsException {
        return service.login(dto.getEmail(),dto.getPassword());
    }
}
