package com.example.calendar.controller;

import com.example.calendar.service.CalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    // Added refMonth parameter to support dynamic middle month
    @GetMapping("/api/calendar/rolling")
    public ResponseEntity<Map<String, Object>> rollingCalendar(
            @RequestParam(required = false) String refMonth // format: yyyy-MM
    ) {
        Map<String, Object> cal = calendarService.getRollingCalendar(refMonth);
        return ResponseEntity.ok(cal);
    }
}
