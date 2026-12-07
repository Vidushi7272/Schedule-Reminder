package com.vidushi.schedulereminder.Service;

import com.vidushi.schedulereminder.DTO.LoginResponseDTO;
import com.vidushi.schedulereminder.DTO.RegistrationDTO;
import com.vidushi.schedulereminder.Exception.InvalidCredentialsException;
import com.vidushi.schedulereminder.Exception.PasswordNotValidLengthException;
import com.vidushi.schedulereminder.Exception.UserAlreadyKnownException;
import com.vidushi.schedulereminder.Module.Role;
import com.vidushi.schedulereminder.Module.User;
import com.vidushi.schedulereminder.Repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository repo;
    private final JWTService JWT;
    public AuthService(UserRepository repo, PasswordEncoder passwordEncoder, JWTService jwt){
        this.repo=repo;
        this.passwordEncoder=passwordEncoder;
        JWT = jwt;
    }
    public void Register( RegistrationDTO user) {
        if(checkUser(user.getEmail())){
          throw new UserAlreadyKnownException("User already exists on this email!");
        }
        if(checkPasswordBytes(user.getPassword())){
            throw new PasswordNotValidLengthException("Byte size of passwords is exceeding 72Bytes");
        }
        User User= new User();
        User.setName(user.getName());
        User.setEmail(user.getEmail());
        User.setPassword(Encode(user.getPassword()));
        User.setRole(Role.USER);
        repo.save(User);
    }
    public boolean checkUser(String Email){
      return repo.existsByEmail(Email);
    }
    public boolean checkPasswordBytes(String password){
        return password.getBytes(StandardCharsets.UTF_8).length>72;
    }
    public String Encode (String password){
       return passwordEncoder.encode(password);
    }

    public LoginResponseDTO login(String email, String password) throws InvalidCredentialsException {
        User user= repo.findByEmail(email).orElseThrow(()-> new InvalidCredentialsException("Invalid credentials"));
        if (passwordEncoder.matches(password, user.getPassword())){
            String token= JWT.generateToken(user.getId(),user.getRole());
            LoginResponseDTO response= new LoginResponseDTO(token,"Bearer",1800,user.getId(),
                    user.getName(),
                    user.getRole());
            return response;
        }
        else throw new InvalidCredentialsException("Invalid credentials");
    }
}
