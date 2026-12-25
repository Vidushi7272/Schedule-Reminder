package com.vidushi.schedulereminder.Repository;

import com.vidushi.schedulereminder.Module.timeTableEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface timeTableEntryRepo extends JpaRepository<timeTableEntry, Long> {

    // Get all entries belonging to a user
    List<timeTableEntry> findAllBySubject_User_Id(Long userId);

    // Get entries for a particular day belonging to a user
    List<timeTableEntry> findByDayAndSubject_User_IdOrderByStartTime(
            DayOfWeek day, Long userId
    );

    // Find a specific entry only if it belongs to the user
    Optional<timeTableEntry> findByIdAndSubject_User_Id(Long id, Long userId);

    // Delete all entries belonging to a user
    void deleteAllBySubject_User_Id(Long userId);
}