package com.example.calendar.model;

public record WeekIndicator(
        int year,
        int weekOfYear,
        int workHolidayCount
) {}
