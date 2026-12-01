package com.campusconnect.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class ValidationUtil {
    private ValidationUtil() {
    }

    public static boolean isValidEmail(String email) {
        return email != null
                && email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.isBlank();
    }

    public static boolean isValidCapacity(int capacity) {
        return capacity > 0;
    }

    public static boolean isValidDateTime(LocalDate date, LocalTime time) {
        return date != null
                && time != null
                && LocalDateTime.of(date, time).isAfter(LocalDateTime.now());
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
}
