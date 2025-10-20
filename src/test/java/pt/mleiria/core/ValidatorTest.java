package pt.mleiria.core;

import org.junit.jupiter.api.Test;
import pt.mleiria.dto.Pair;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    @Test
    void testThrowIfInvalid() {
        try {
            Validator.throwIfInvalid(
                    new Pair<>(5, 10),
                    (a, b) -> a.intValue() != b.intValue(),
                    () -> String.format("First number should equal to the second number. Received %d and %d", 5, 10),
                    IllegalArgumentException::new
            );
            fail();
        }catch (IllegalArgumentException e){
            assertEquals("First number should equal to the second number. Received 5 and 10", e.getMessage());
        }

    }
    @Test
    void testThrowIfInvalidDefault() {
        try {
            Validator.throwIfInvalid(
                    new Pair<>(5, 10),
                    (a, b) -> a.intValue() != b.intValue(),
                    () -> String.format("First number should equal to the second number. Received %d and %d", 5, 10)
            );
            fail();
        }catch (IllegalArgumentException e){
            assertEquals("First number should equal to the second number. Received 5 and 10", e.getMessage());
        }

    }
}