package com.vidushi.schedulereminder.DTO;

import com.vidushi.schedulereminder.Module.Role;

public class LoginResponseDTO {

    private final String token;
    private final String tokenType;
    private final long expiresIn;
    private final Long userId;
    private final String name;
    private final Role role;

    public LoginResponseDTO(String token, String tokenType, long expiresIn,
                            Long userId, String name, Role role) {

        this.token = token;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.userId = userId;
        this.name = name;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }
}