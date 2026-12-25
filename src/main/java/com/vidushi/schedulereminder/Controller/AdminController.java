
package com.vidushi.schedulereminder.Controller;

import com.vidushi.schedulereminder.DTO.AdminUserDTO;
import com.vidushi.schedulereminder.DTO.ApiResponse;
import com.vidushi.schedulereminder.Service.AdminService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<AdminUserDTO>>> getAllUsers() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Users retrieved successfully",
                        adminService.getAllUsers()
                )
        );
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<AdminUserDTO>> getUserById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "User retrieved successfully",
                        adminService.getUserById(id)
                )
        );
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<AdminUserDTO>> updateUserStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled,
            Authentication authentication) {

        Long adminId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "User status updated successfully",
                        adminService.updateUserStatus(id, enabled, adminId)
                )
        );
    }
}
