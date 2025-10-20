package pt.mleiria.core.validation;

import java.util.function.Function;
import java.util.regex.Pattern;


class ExecutableTest {

    static Pattern emailPattern =
            Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,4}$");

    static Function<String, Result<String>> emailChecker = s ->
            s == null
                    ? Result.failure("email must not be null")
                    : s.isEmpty()
                    ? Result.failure("email must not be empty")
                    : emailPattern.matcher(s).matches()
                    ? Result.success(s)
                    : Result.failure("email " + s + " is invalid.");



    static Effect<String> success = s -> System.out.println("Mail sent to " + s);
    static Effect<String> failure = s -> System.err.println("Error message logged: " + s);

    public static void main(String... args) {
        emailChecker.apply("this.is@my.email").bind(success, failure);
        emailChecker.apply(null).bind(success, failure);
        emailChecker.apply("").bind(success, failure);
        emailChecker.apply("john.doe@acme.com").bind(success, failure);


    }
}