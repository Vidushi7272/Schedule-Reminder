
package com.vidushi.schedulereminder.Service;

import com.vidushi.schedulereminder.DTO.LoginResponseDTO;
import com.vidushi.schedulereminder.DTO.RegistrationDTO;
import com.vidushi.schedulereminder.Exception.InvalidCredentialsException;
import com.vidushi.schedulereminder.Exception.PasswordNotValidLengthException;
import com.vidushi.schedulereminder.Exception.UserAlreadyKnownException;
import com.vidushi.schedulereminder.Module.Role;
import com.vidushi.schedulereminder.Module.User;
import com.vidushi.schedulereminder.Repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository repo;
    private final JWTService jwt;

    public AuthService(
            UserRepository repo,
            PasswordEncoder passwordEncoder,
            JWTService jwt
    ) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
        this.jwt = jwt;
    }

    public void Register(RegistrationDTO user) {

        if (checkUser(user.getEmail())) {
            throw new UserAlreadyKnownException(
                    "User already exists on this email!"
            );
        }

        if (checkPasswordBytes(user.getPassword())) {
            throw new PasswordNotValidLengthException(
                    "Byte size of passwords is exceeding 72Bytes"
            );
        }

        User newUser = new User();

        newUser.setName(user.getName());
        newUser.setEmail(user.getEmail());
        newUser.setPassword(Encode(user.getPassword()));

        // Public registration can only create USER accounts.
        newUser.setRole(Role.USER);
        newUser.setEnabled(true);

        repo.save(newUser);
    }

    public boolean checkUser(String email) {
        return repo.existsByEmail(email);
    }

    public boolean checkPasswordBytes(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > 72;
    }

    public String Encode(String password) {
        return passwordEncoder.encode(password);
    }

    public LoginResponseDTO login(String email, String password)
            throws InvalidCredentialsException {

        User user = repo.findByEmail(email)
                .orElseThrow(() ->
                        new InvalidCredentialsException("Invalid credentials")
                );

        // Disabled accounts cannot log in.
        if (!user.isEnabled()) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        String token = jwt.generateToken(user.getId(), user.getRole());

        return new LoginResponseDTO(
                token,
                "Bearer",
                1800,
                user.getId(),
                user.getName(),
                user.getRole()
        );
    }
}
