
package com.vidushi.schedulereminder.DTO;

import com.vidushi.schedulereminder.Module.RepeatType;
import java.time.LocalDateTime;

public class ReminderResponseDTO {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime deadline;
    private LocalDateTime nextReminderTime;
    private RepeatType repeatType;
    private boolean completed;
    private Long subjectId;

    public ReminderResponseDTO(
            Long id,
            String title,
            String description,
            LocalDateTime createdAt,
            LocalDateTime deadline,
            LocalDateTime nextReminderTime,
            RepeatType repeatType,
            boolean completed,
            Long subjectId
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        this.deadline = deadline;
        this.nextReminderTime = nextReminderTime;
        this.repeatType = repeatType;
        this.completed = completed;
        this.subjectId = subjectId;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public LocalDateTime getNextReminderTime() {
        return nextReminderTime;
    }

    public RepeatType getRepeatType() {
        return repeatType;
    }

    public boolean isCompleted() {
        return completed;
    }

    public Long getSubjectId() {
        return subjectId;
    }
}
