
package com.vidushi.schedulereminder.Service;

import com.vidushi.schedulereminder.DTO.TimetableEntryResponseDTO;
import com.vidushi.schedulereminder.Module.Subject;
import com.vidushi.schedulereminder.Module.timeTableEntry;
import com.vidushi.schedulereminder.Repository.SubjectRepo;
import com.vidushi.schedulereminder.Repository.timeTableEntryRepo;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.List;

@Service
public class EntryService {

    private final timeTableEntryRepo repo;
    private final SubjectRepo repo2;

    public EntryService(timeTableEntryRepo repo, SubjectRepo repo2) {
        this.repo = repo;
        this.repo2 = repo2;
    }

    private TimetableEntryResponseDTO convertToDTO(timeTableEntry entry) {
        return new TimetableEntryResponseDTO(
                entry.getId(),
                entry.getDay(),
                entry.getStartTime(),
                entry.getEndTime(),
                entry.getSubject().getId()
        );
    }

    public TimetableEntryResponseDTO create(timeTableEntry entry, Long userId) {

        if (entry.getSubject() == null || entry.getSubject().getId() == null) {
            throw new IllegalArgumentException("Subject cannot be null");
        }

        Subject subject = repo2.findByIdAndUser_Id(
                entry.getSubject().getId(), userId
        ).orElseThrow(() -> new EntityNotFoundException("Subject not found"));

        entry.setSubject(subject);

        return convertToDTO(repo.save(entry));
    }

    public List<TimetableEntryResponseDTO> getAll(Long userId) {
        return repo.findAllBySubject_User_Id(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<TimetableEntryResponseDTO> getByDay(DayOfWeek day, Long userId) {
        return repo.findByDayAndSubject_User_IdOrderByStartTime(day, userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public TimetableEntryResponseDTO update(
            Long id, timeTableEntry entry, Long userId) {

        timeTableEntry e = repo.findByIdAndSubject_User_Id(id, userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Timetable entry not found"));

        if (entry.getSubject() == null || entry.getSubject().getId() == null) {
            throw new IllegalArgumentException("Subject cannot be null");
        }

        Subject subject = repo2.findByIdAndUser_Id(
                entry.getSubject().getId(), userId
        ).orElseThrow(() -> new EntityNotFoundException("Subject not found"));

        e.setEndTime(entry.getEndTime());
        e.setStartTime(entry.getStartTime());
        e.setSubject(subject);
        e.setDay(entry.getDay());

        return convertToDTO(repo.save(e));
    }

    public void delete(Long id, Long userId) {

        timeTableEntry e = repo.findByIdAndSubject_User_Id(id, userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Timetable entry not found"));

        repo.delete(e);
    }

    public void deleteAll(Long userId) {
        repo.deleteAllBySubject_User_Id(userId);
    }
}
