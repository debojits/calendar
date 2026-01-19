package com.example.calendar.model;

import java.time.LocalDate;

public record Holiday(
        LocalDate date,
        String name,
        HolidayType type
) {}
