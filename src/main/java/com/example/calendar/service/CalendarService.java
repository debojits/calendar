package com.example.calendar.service;

import com.example.calendar.exception.CalendarServiceException;
import com.example.calendar.model.*;
import com.example.calendar.util.IcsHolidayLoader;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;

@Service
public class CalendarService {

    private final IcsHolidayLoader icsHolidayLoader;
    private final GooglePublicHolidayService googlePublicHolidayService;

    public CalendarService(
            IcsHolidayLoader icsHolidayLoader,
            GooglePublicHolidayService googlePublicHolidayService
    ) {
        this.icsHolidayLoader = icsHolidayLoader;
        this.googlePublicHolidayService = googlePublicHolidayService;
    }

    public Map<String, Object> getRollingCalendar(String refMonth) {

        try {
            LocalDate today = LocalDate.now();
            LocalDate middleMonth = (refMonth != null)
                    ? LocalDate.parse(refMonth + "-01")
                    : today;

            // For UI: show 3 months at a time (prev, current, next)
            LocalDate start = middleMonth.minusMonths(11);
            LocalDate end = middleMonth.plusMonths(11);

            // Full holiday range: ±11 months from today
            LocalDate rangeStart = today.minusMonths(11);
            LocalDate rangeEnd = today.plusMonths(12);

            List<Holiday> icsHolidays = icsHolidayLoader.load();
            List<Holiday> googleHolidays =
                    googlePublicHolidayService.getPublicHolidays(rangeStart, rangeEnd);

            List<Holiday> allHolidays = new ArrayList<>();
            allHolidays.addAll(icsHolidays);
            allHolidays.addAll(googleHolidays);

            Map<LocalDate, List<Holiday>> holidayMap = new HashMap<>();
            allHolidays.forEach(h ->
                    holidayMap.computeIfAbsent(h.date(), d -> new ArrayList<>()).add(h)
            );

            List<CalendarDay> days = new ArrayList<>();
            LocalDate cursor = start.withDayOfMonth(1);

            while (!cursor.isAfter(end.withDayOfMonth(end.lengthOfMonth()))) {
                List<Holiday> holidays = holidayMap.getOrDefault(cursor, List.of());

                boolean isWorkHoliday =
                        holidays.stream().anyMatch(h -> h.type() == HolidayType.WORK);

                List<Holiday> dayHolidays =
                        holidays.stream()
                                .sorted(Comparator.comparing(h -> h.type() != HolidayType.WORK))
                                .toList();

                days.add(new CalendarDay(cursor, cursor.equals(today), isWorkHoliday, dayHolidays));
                cursor = cursor.plusDays(1);
            }

            // Week indicators
            Map<String, Long> weekCounts = new HashMap<>();
            WeekFields wf = WeekFields.ISO;

            for (Holiday h : allHolidays) {
                if (h.type() == HolidayType.WORK) {
                    String key = h.date().getYear() + "-" + h.date().get(wf.weekOfYear());
                    weekCounts.put(key, weekCounts.getOrDefault(key, 0L) + 1);
                }
            }

            List<WeekIndicator> indicators = new ArrayList<>();
            weekCounts.forEach((k, v) -> {
                String[] p = k.split("-");
                indicators.add(new WeekIndicator(
                        Integer.parseInt(p[0]),
                        Integer.parseInt(p[1]),
                        v.intValue()
                ));
            });

            return Map.of(
                    "days", days,
                    "weekIndicators", indicators
            );

        } catch (Exception ex) {
            throw new CalendarServiceException("Failed to build rolling calendar", ex);
        }
    }
}
