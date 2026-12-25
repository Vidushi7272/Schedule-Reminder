
package com.vidushi.schedulereminder.Service;

import com.vidushi.schedulereminder.DTO.ReminderResponseDTO;
import com.vidushi.schedulereminder.Module.Reminder;
import com.vidushi.schedulereminder.Module.RepeatType;
import com.vidushi.schedulereminder.Module.Subject;
import com.vidushi.schedulereminder.Repository.ReminderRepository;
import com.vidushi.schedulereminder.Repository.SubjectRepo;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReminderService {

    private final ReminderRepository reminderRepo;
    private final SubjectRepo subjectRepo;

    public ReminderService(ReminderRepository reminderRepo, SubjectRepo subjectRepo) {
        this.reminderRepo = reminderRepo;
        this.subjectRepo = subjectRepo;
    }

    private ReminderResponseDTO convertToDTO(Reminder reminder) {
        return new ReminderResponseDTO(
                reminder.getId(),
                reminder.getTitle(),
                reminder.getDescription(),
                reminder.getCreatedAt(),
                reminder.getDeadline(),
                reminder.getNextReminderTime(),
                reminder.getRepeatType(),
                reminder.isCompleted(),
                reminder.getSubject().getId()
        );
    }

    private void validateRepeatType(Reminder reminder) {
        LocalDateTime createdAt = reminder.getCreatedAt();
        LocalDateTime deadline = reminder.getDeadline();

        if (deadline == null || !deadline.isAfter(createdAt)) {
            throw new IllegalArgumentException("Deadline must be after creation time.");
        }

        Duration duration = Duration.between(createdAt, deadline);
        RepeatType type = reminder.getRepeatType();

        if (duration.compareTo(Duration.ofHours(1)) <= 0) {
            if (type != RepeatType.ONCE) {
                throw new IllegalArgumentException("Only ONCE reminders are allowed for deadlines within 1 hour.");
            }
        } else if (duration.compareTo(Duration.ofHours(24)) <= 0) {
            if (type != RepeatType.ONCE && type != RepeatType.HOURLY) {
                throw new IllegalArgumentException("Only ONCE or HOURLY reminders are allowed for this deadline.");
            }
        } else if (duration.compareTo(Duration.ofDays(7)) <= 0) {
            if (type != RepeatType.ONCE && type != RepeatType.HOURLY && type != RepeatType.DAILY) {
                throw new IllegalArgumentException("Only ONCE, HOURLY or DAILY reminders are allowed for this deadline.");
            }
        }
    }

    private void calculateNextReminderTime(Reminder reminder) {
        LocalDateTime createdAt = reminder.getCreatedAt();

        switch (reminder.getRepeatType()) {
            case ONCE -> reminder.setNextReminderTime(reminder.getDeadline());
            case HOURLY -> reminder.setNextReminderTime(createdAt.plusHours(1));
            case DAILY -> reminder.setNextReminderTime(createdAt.plusDays(1));
            case WEEKLY -> reminder.setNextReminderTime(createdAt.plusWeeks(1));
        }
    }

    @Transactional
    public ReminderResponseDTO addReminder(Reminder reminder, Long userId) {
        if (reminder.getSubject() == null || reminder.getSubject().getId() == null) {
            throw new IllegalArgumentException("Subject is required.");
        }

        Subject subject = subjectRepo.findByIdAndUser_Id(reminder.getSubject().getId(), userId)
                .orElseThrow(() -> new EntityNotFoundException("Subject not found"));

        reminder.setSubject(subject);
        reminder.setCreatedAt(LocalDateTime.now());

        if (reminder.getRepeatType() == null) {
            reminder.setRepeatType(RepeatType.ONCE);
        }

        validateRepeatType(reminder);
        calculateNextReminderTime(reminder);

        return convertToDTO(reminderRepo.save(reminder));
    }

    public List<ReminderResponseDTO> viewAllReminders(Long userId) {
        return reminderRepo.findAllBySubject_User_Id(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public ReminderResponseDTO viewOneReminder(Long id, Long userId) {
        Reminder reminder = reminderRepo.findByIdAndSubject_User_Id(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Reminder not found"));

        return convertToDTO(reminder);
    }

    @Transactional
    public ReminderResponseDTO editReminder(Reminder reminder, Long id, Long userId) {
        Reminder existing = reminderRepo.findByIdAndSubject_User_Id(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Reminder not found"));

        if (reminder.getSubject() == null || reminder.getSubject().getId() == null) {
            throw new IllegalArgumentException("Subject is required.");
        }

        Subject subject = subjectRepo.findByIdAndUser_Id(reminder.getSubject().getId(), userId)
                .orElseThrow(() -> new EntityNotFoundException("Subject not found"));

        existing.setTitle(reminder.getTitle());
        existing.setDescription(reminder.getDescription());
        existing.setDeadline(reminder.getDeadline());
        existing.setRepeatType(reminder.getRepeatType());
        existing.setCompleted(reminder.isCompleted());
        existing.setSubject(subject);

        if (existing.getRepeatType() == null) {
            existing.setRepeatType(RepeatType.ONCE);
        }

        // Preserve the original creation timestamp.
        validateRepeatType(existing);
        calculateNextReminderTime(existing);

        return convertToDTO(reminderRepo.save(existing));
    }

    public void deleteReminder(Long id, Long userId) {
        Reminder reminder = reminderRepo.findByIdAndSubject_User_Id(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Reminder not found"));

        reminderRepo.delete(reminder);
    }
    @Transactional
    public void deleteAllReminders(Long userId) {
        reminderRepo.deleteAllBySubject_User_Id(userId);
    }
}
