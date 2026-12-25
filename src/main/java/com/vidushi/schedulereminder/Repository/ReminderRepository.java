package com.vidushi.schedulereminder.Repository;

import com.vidushi.schedulereminder.Module.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    // Used by ReminderScheduler
    List<Reminder> findByCompletedFalseAndNextReminderTimeLessThanEqual(
            LocalDateTime current
    );

    // Used for user-specific reminder access
    List<Reminder> findAllBySubject_User_Id(Long userId);

    Optional<Reminder> findByIdAndSubject_User_Id(Long id, Long userId);

    void deleteAllBySubject_User_Id(Long userId);
}