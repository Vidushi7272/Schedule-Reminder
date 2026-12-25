package com.vidushi.schedulereminder.DTO;

import com.vidushi.schedulereminder.Module.Role;

public class AdminUserDTO {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private boolean enabled;

    public AdminUserDTO(Long id, String name, String email, Role role, boolean enabled) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.enabled = enabled;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
