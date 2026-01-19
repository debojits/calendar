package com.example.calendar.model;

import java.time.LocalDate;
import java.util.List;

public record CalendarDay(
        LocalDate date,
        boolean today,
        boolean isWorkHoliday,
        List<Holiday> holidays
) {}
