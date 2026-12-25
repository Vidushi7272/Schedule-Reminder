
package com.vidushi.schedulereminder.Service;

import com.vidushi.schedulereminder.DTO.AdminUserDTO;
import com.vidushi.schedulereminder.Module.User;
import com.vidushi.schedulereminder.Repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // View all registered users
    public List<AdminUserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // View a particular user
    public AdminUserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return convertToDTO(user);
    }

    // Disable or enable a user's account
    @Transactional
    public AdminUserDTO updateUserStatus(Long id, boolean enabled, Long adminId) {

        if (id.equals(adminId) && !enabled) {
            throw new IllegalArgumentException("You cannot disable your own account");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setEnabled(enabled);

        User updatedUser = userRepository.save(user);

        return convertToDTO(updatedUser);
    }

    // Convert User entity into a safe DTO
    private AdminUserDTO convertToDTO(User user) {
        return new AdminUserDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled()
        );
    }
}

