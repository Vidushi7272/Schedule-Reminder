
package com.vidushi.schedulereminder.Controller;

import com.vidushi.schedulereminder.DTO.ApiResponse;
import com.vidushi.schedulereminder.DTO.SubjectResponseDTO;
import com.vidushi.schedulereminder.Module.Subject;
import com.vidushi.schedulereminder.Service.SubjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SubjectController {

    private final SubjectService service;

    public SubjectController(SubjectService service) {
        this.service = service;
    }

    @PostMapping("/Subject")
    public ResponseEntity<ApiResponse<SubjectResponseDTO>> addNew(
            @RequestBody @Valid Subject subject,
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        SubjectResponseDTO saved = service.addNew(subject, userId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Subject created successfully", saved));
    }

    @GetMapping("/Subject")
    public ResponseEntity<ApiResponse<List<SubjectResponseDTO>>> view(
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Subjects retrieved successfully",
                        service.view(userId))
        );
    }

    @PutMapping("/Subject/{id}")
    public ResponseEntity<ApiResponse<SubjectResponseDTO>> edit(
            @RequestBody @Valid Subject subject,
            @PathVariable Long id,
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Subject updated successfully",
                        service.edit(subject, id, userId))
        );
    }

    @DeleteMapping("/Subject/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();
        service.delete(id, userId);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Subject deleted successfully", null)
        );
    }

    @DeleteMapping("/Subject/all")
    public ResponseEntity<ApiResponse<Void>> deleteAll(
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();
        service.deleteAll(userId);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "All subjects deleted successfully", null)
        );
    }
}
