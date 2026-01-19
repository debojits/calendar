package com.example.calendar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class CalendarWidgetApplication {

    public static void main(String[] args) {
        SpringApplication.run(CalendarWidgetApplication.class, args);
    }
}
