package com.example.calendar.service;

import com.example.calendar.model.Holiday;
import com.example.calendar.util.IcsHolidayLoader;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class HolidayService {

    private final List<Holiday> holidays;

    public HolidayService(IcsHolidayLoader loader) {
        this.holidays = loader.load();
    }

    public List<Holiday> getHolidays(LocalDate from, LocalDate to) {
//        return holidays.stream()
//                .filter(h -> !h.date().isBefore(from) && !h.date().isAfter(to))
//                .toList();
        return null;
    }
}
