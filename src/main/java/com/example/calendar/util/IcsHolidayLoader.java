package com.example.calendar.util;

import com.example.calendar.model.Holiday;
import com.example.calendar.model.HolidayType;
import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class IcsHolidayLoader {

    public List<Holiday> load() {
        List<Holiday> holidays = new ArrayList<>();

        // RELAXED PARSING
        System.setProperty("ical4j.unfolding.relaxed", "true");
        System.setProperty("ical4j.parsing.relaxed", "true");

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("holidays.ics")) {

            if (is == null) {
                throw new IllegalStateException("holidays.ics not found on classpath");
            }

            CalendarBuilder builder = new CalendarBuilder();
            Calendar calendar = builder.build(is);

            for (Object obj : calendar.getComponents("VEVENT")) {
                VEvent event = (VEvent) obj;

                LocalDate date = event.getStartDate()
                        .map(dtStart -> LocalDate.parse(dtStart.getDate().toString()))
                        .orElseThrow(() -> new IllegalStateException("Event has no start date"));

                String name = event.getSummary()
                        .map(summary -> summary.getValue())
                        .orElseThrow(() -> new IllegalStateException("Event has no summary"));

                HolidayType type = name.toLowerCase().contains("work")
                        ? HolidayType.WORK
                        : HolidayType.REGULAR;

                holidays.add(new Holiday(date, name, type));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load holidays", e);
        }

        return holidays;
    }
}
