package com.vidushi.schedulereminder.DTO;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class TimetableEntryResponseDTO {
    Long id;
    DayOfWeek day;
    LocalTime startTime;
    LocalTime endTime;
    Long subjectId;
    public TimetableEntryResponseDTO(
            Long id,
            DayOfWeek day,
            LocalTime startTime,
            LocalTime endTime,
            Long subjectId
    ) {
        this.id = id;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.subjectId = subjectId;
    }

    public Long getId() {
        return id;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Long getSubjectId() {
        return subjectId;
    }
}
