package com.vidushi.schedulereminder.Service;

import com.vidushi.schedulereminder.DTO.RegistrationDTO;
import com.vidushi.schedulereminder.Exception.PasswordNotValidLengthException;
import com.vidushi.schedulereminder.Exception.UserAlreadyKnownException;
import com.vidushi.schedulereminder.Module.Role;
import com.vidushi.schedulereminder.Module.User;
import com.vidushi.schedulereminder.Repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository repo;
    public AuthService(UserRepository repo,PasswordEncoder passwordEncoder){
        this.repo=repo;
        this.passwordEncoder=passwordEncoder;
    }
    public void Register(@Valid RegistrationDTO user) throws PasswordNotValidLengthException {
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
}
