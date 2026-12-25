
package com.vidushi.schedulereminder.Controller;

import com.vidushi.schedulereminder.DTO.ApiResponse;
import com.vidushi.schedulereminder.DTO.TimetableEntryResponseDTO;
import com.vidushi.schedulereminder.Module.timeTableEntry;
import com.vidushi.schedulereminder.Service.EntryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;

@RestController
public class timeTableEntryController {

    private final EntryService service;

    public timeTableEntryController(EntryService service) {
        this.service = service;
    }

    @PostMapping("/Entry")
    public ResponseEntity<ApiResponse<TimetableEntryResponseDTO>> create(
            @RequestBody timeTableEntry entry,
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();

        validateTime(entry);

        TimetableEntryResponseDTO saved = service.create(entry, userId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true, "Timetable entry created successfully", saved
                ));
    }

    @GetMapping("/Entry")
    public ResponseEntity<ApiResponse<List<TimetableEntryResponseDTO>>> getAll(
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Timetable entries retrieved successfully",
                        service.getAll(userId)
                )
        );
    }

    @GetMapping("/day")
    public ResponseEntity<ApiResponse<List<TimetableEntryResponseDTO>>> getByDay(
            @RequestParam(name = "day") DayOfWeek day,
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Timetable entries retrieved successfully",
                        service.getByDay(day, userId)
                )
        );
    }

    @PutMapping("/Entry/{id}")
    public ResponseEntity<ApiResponse<TimetableEntryResponseDTO>> update(
            @PathVariable Long id,
            @RequestBody timeTableEntry entry,
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();

        validateTime(entry);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Timetable entry updated successfully",
                        service.update(id, entry, userId)
                )
        );
    }

    @DeleteMapping("/Entry/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();

        service.delete(id, userId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, "Timetable entry deleted successfully", null
                )
        );
    }

    @DeleteMapping("/Entry/all")
    public ResponseEntity<ApiResponse<Void>> deleteAll(
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();

        service.deleteAll(userId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, "All timetable entries deleted successfully", null
                )
        );
    }

    private void validateTime(timeTableEntry entry) {
        if (entry.getStartTime() == null || entry.getEndTime() == null ||
                !entry.getStartTime().isBefore(entry.getEndTime())) {
            throw new IllegalArgumentException(
                    "Start time must be before end time"
            );
        }
    }
}
