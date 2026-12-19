package com.pharmacy.pharmacy_sell_app.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateUtils {
    private static final DateTimeFormatter OUT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static String format(String iso) { return LocalDate.parse(iso).format(OUT); }
    public static boolean isExpired(String iso) { return LocalDate.parse(iso).isBefore(LocalDate.now()); }
}