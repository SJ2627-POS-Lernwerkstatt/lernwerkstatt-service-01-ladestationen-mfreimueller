package businessservice.foundation;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;

public final class Ensurer {

    public static <T> T notNull(T value) {
        if (value == null) {
            throw new IllegalArgumentException("value must not be null");
        }

        return value;
    }

    public static String notEmptyOrWhitespace(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("value must not be empty or whitespace");
        }

        return value;
    }

    public static void dateBeforeDate(Temporal before, Temporal after) {
        if (before.until(after, ChronoUnit.NANOS) < 0) {
            throw new IllegalArgumentException("before must be before after");
        }
    }

    public static <T extends Number> T positiveOrZero(T value) {
        if (value instanceof Integer intVal && intVal < 0) {
            throw new IllegalArgumentException("value must be >= 0");
        }

        return value;
    }

    private Ensurer() {}
}
