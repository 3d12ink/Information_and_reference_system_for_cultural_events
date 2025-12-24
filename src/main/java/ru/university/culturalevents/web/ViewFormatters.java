package ru.university.culturalevents.web;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/** Helper bean for Thymeleaf templates. */
@Component("fmt")
public class ViewFormatters {

    private static final ZoneId ZONE = ZoneId.of("Europe/Amsterdam");
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String dt(Instant instant) {
        if (instant == null) {
            return "—";
        }
        return DT.format(ZonedDateTime.ofInstant(instant, ZONE));
    }
}