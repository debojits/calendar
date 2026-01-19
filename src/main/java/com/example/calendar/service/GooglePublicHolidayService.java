package com.example.calendar.service;

import com.example.calendar.model.Holiday;
import com.example.calendar.model.HolidayType;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GooglePublicHolidayService {

    private static final Logger logger = LoggerFactory.getLogger(GooglePublicHolidayService.class);


    private final Calendar calendar;
    private final String apiKey;

    private static final String CALENDAR_ID =
            "en.indian#holiday@group.v.calendar.google.com";

    public GooglePublicHolidayService(@Value("${google.apiKey}") String apiKey) {
        this.apiKey = apiKey;

        this.calendar = new Calendar.Builder(
                new NetHttpTransport(),
                JacksonFactory.getDefaultInstance(),
                (HttpRequestInitializer) request -> {}
        ).setApplicationName("Calendar Widget").build();
    }

    @Cacheable(value = "googleHolidays", key = "#from.toString() + '_' + #to.toString()")
    public List<Holiday> getPublicHolidays(LocalDate from, LocalDate to) throws Exception {

        // This log only happens if the method is actually called (cache MISS)
        logger.info("Fetching holidays from Google API for range {} to {}", from, to);

        try {
            var timeMin = new com.google.api.client.util.DateTime(
                    from.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());

            var timeMax = new com.google.api.client.util.DateTime(
                    to.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());

            var events = calendar.events()
                    .list(CALENDAR_ID)
                    .setKey(apiKey)        // 🔥 THIS IS THE FIX
                    .setTimeMin(timeMin)
                    .setTimeMax(timeMax)
                    .setSingleEvents(true)
                    .setOrderBy("startTime")
                    .execute()
                    .getItems();

            return events.stream()
                    .filter(e -> e.getStart().getDate() != null)
                    .map(this::toHoliday)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private Holiday toHoliday(Event event) {
        LocalDate date = LocalDate.parse(event.getStart().getDate().toString());
        String name = event.getSummary();

        HolidayType type = name.toLowerCase().contains("work")
                ? HolidayType.WORK
                : HolidayType.REGULAR;

        return new Holiday(date, name, type);
    }
}
