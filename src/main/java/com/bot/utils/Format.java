package com.bot.utils;

import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class Format {

    public String formatDateAndHour(Date date) {

        String dateFormat = date
                .toInstant()
                .atZone(java.time.ZoneId.of("America/Sao_Paulo"))
                .toLocalDateTime()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        return dateFormat;
    }

    public LocalDate formatDate(String date) {
        DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        LocalDate format = LocalDate.parse(date, DATE_FORMAT);

        return format;
    }

}
