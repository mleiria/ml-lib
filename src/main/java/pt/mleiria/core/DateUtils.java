package pt.mleiria.core;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

public class DateUtils {

    public enum DateAggregation {
        NONE,
        HOURLY,
        DAILY,
        WEEKLY,
        MONTHLY,
        YEARLY
    }

    // 1. Define the desired date format and timezone.
    //    'HH' is for 24-hour format. Use 'hh' for 12-hour format with an am/pm marker (a).
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    //    Use ZoneId.systemDefault() for the user's local timezone,
    //    or a specific one like ZoneId.of("UTC").
    private static final ZoneId timeZone = ZoneId.systemDefault();

    // 2. Define the conversion logic as a Function.
    //    This function takes a Long (milliseconds) and returns a String.
    public static final Function<Long, String> convertTimestampToString = millis ->
            Instant.ofEpochMilli(millis)         // Create an Instant from milliseconds (UTC)
                    .atZone(timeZone)            // Apply the desired timezone
                    .format(formatter);

    public static final Function<Long, LocalDateTime> convertTimestampToLocalDateTime = millis ->
            Instant.ofEpochMilli(millis)         // Create an Instant from milliseconds (UTC)
                    .atZone(timeZone)            // Apply the desired timezone
                    .toLocalDateTime();         // Convert to LocalDateTime
}
