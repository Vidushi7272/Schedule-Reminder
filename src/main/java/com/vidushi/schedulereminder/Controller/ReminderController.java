
package com.vidushi.schedulereminder.Controller;

import com.vidushi.schedulereminder.DTO.ApiResponse;
import com.vidushi.schedulereminder.DTO.ReminderResponseDTO;
import com.vidushi.schedulereminder.Module.Reminder;
import com.vidushi.schedulereminder.Service.ReminderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @PostMapping("/Reminder")
    public ResponseEntity<ApiResponse<ReminderResponseDTO>> addReminder(
            @Valid @RequestBody Reminder reminder,
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        ReminderResponseDTO saved =
                reminderService.addReminder(reminder, userId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true, "Reminder created successfully", saved
                ));
    }

    @GetMapping("/Reminder")
    public ResponseEntity<ApiResponse<List<ReminderResponseDTO>>> viewAllReminders(
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Reminders retrieved successfully",
                        reminderService.viewAllReminders(userId)
                )
        );
    }

    @GetMapping("/Reminder/{id}")
    public ResponseEntity<ApiResponse<ReminderResponseDTO>> viewOneReminder(
            @PathVariable Long id,
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Reminder retrieved successfully",
                        reminderService.viewOneReminder(id, userId)
                )
        );
    }

    @PutMapping("/Reminder/{id}")
    public ResponseEntity<ApiResponse<ReminderResponseDTO>> editReminder(
            @Valid @RequestBody Reminder reminder,
            @PathVariable Long id,
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Reminder updated successfully",
                        reminderService.editReminder(reminder, id, userId)
                )
        );
    }

    @DeleteMapping("/Reminder/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReminder(
            @PathVariable Long id,
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        reminderService.deleteReminder(id, userId);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Reminder deleted successfully", null)
        );
    }

    @DeleteMapping("/Reminder/all")
    public ResponseEntity<ApiResponse<Void>> deleteAllReminders(
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        reminderService.deleteAllReminders(userId);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "All reminders deleted successfully", null)
        );
    }
}
