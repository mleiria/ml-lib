package pt.mleiria.core;

import org.junit.jupiter.api.Test;
import pt.mleiria.core.validation.Effect;
import pt.mleiria.core.validation.Result;

import java.util.function.Function;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static pt.mleiria.core.Case.match;
import static pt.mleiria.core.Case.mcase;
import static pt.mleiria.core.validation.Result.failure;
import static pt.mleiria.core.validation.Result.success;

class CaseTest {

    static Pattern emailPattern =
            Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,4}$");

    static Effect<String> success = s -> System.out.println("Mail sent to " + s);
    static Effect<String> failure = s -> System.err.println("Error message logged: " + s);

    static Function<String, Result<String>> emailChecker = s -> match(
            mcase(() -> success(s)),
            mcase(() -> s == null, () -> failure("email must not be null")),
            mcase(() -> s.isEmpty(), () -> failure("email must not be empty")),
            mcase(() -> !emailPattern.matcher(s).matches(), () -> failure("email " + s + " is invalid."))
    );


    public static void main(String... args) {
        emailChecker.apply("this.is@my.email").bind(success, failure);
        emailChecker.apply(null).bind(success, failure);
        emailChecker.apply("").bind(success, failure);
        emailChecker.apply("john.doe@acme.com").bind(success, failure);


    }

    @Test
    public void testMatch() {
        Pattern emailPattern =
                Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,4}$");

        Wrapper<String> successWrapper = new Wrapper<>();
        Wrapper<String> failureWrapper = new Wrapper<>();

        Effect<String> success = s -> successWrapper.value = s;

        Effect<String> failure = s -> failureWrapper.value = s;


        Function<String, Result<String>> emailChecker = s -> match(
                mcase(() -> success(s)),
                mcase(() -> s == null, () -> failure("email must not be null.")),
                mcase(() -> s.length() == 0, () ->
                        failure("email must not be empty.")),
                mcase(() -> !emailPattern.matcher(s).matches(), () ->
                        failure("email " + s + " is invalid."))
        );

        emailChecker.apply("this.is@my.email").bind(success, failure);
        assertEquals("email this.is@my.email is invalid.", failureWrapper.value);
        emailChecker.apply(null).bind(success, failure);
        assertEquals("email must not be null.", failureWrapper.value);
        emailChecker.apply("").bind(success, failure);
        assertEquals("email must not be empty.", failureWrapper.value);
        emailChecker.apply("john.doe@acme.com").bind(success, failure);
        assertEquals("john.doe@acme.com", successWrapper.value);
    }

    private static class Wrapper<T> {
        public T value;
    }

}