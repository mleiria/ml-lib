package pt.mleiria.core;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static pt.mleiria.core.DateUtils.convertTimestampToString;

class DateUtilsTest {

    @Test
    public void testConvertTimestampToString() {
        // Given
        long timestamp = 1700000000000L; // Example timestamp in milliseconds

        // When
        String formattedDate = convertTimestampToString.apply(timestamp);

        // Then
        assertNotNull(formattedDate);
        System.out.println("Formatted Date: " + formattedDate);
        // Note: The exact output will depend on the system's default timezone.
    }

    @Test
    public void testConvertTimestampListToString() {
        // Example 2: Converting a list of timestamps using a Stream
        List<Long> timestamps = Arrays.asList(
                1757502300000L,
                1757502240000L,
                1757502180000L,
                1757502120000L
        );

        System.out.println("List conversion using a Stream:");
        final List<String> converted = timestamps.stream()
                .map(convertTimestampToString) // Apply the function to each item in the stream
                .toList();
        assertNotNull(converted);
        assertEquals("2025-09-10 12:05:00", converted.get(0));
        assertEquals(4, converted.size());
    }

}