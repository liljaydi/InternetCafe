package ui;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Utility class for formatting durations, dates, and monetary values for display.

final class Formats {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("MMM d, h:mm a");

    private Formats() {}

    static String duration(Duration d) {
        long s = Math.max(0, d.getSeconds());
        return String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }

    static String dateTime(LocalDateTime t) {
        return t.format(DATE_TIME);
    }
    
    static String money(double amount) {
        return String.format("%.2f", amount);
    }
}