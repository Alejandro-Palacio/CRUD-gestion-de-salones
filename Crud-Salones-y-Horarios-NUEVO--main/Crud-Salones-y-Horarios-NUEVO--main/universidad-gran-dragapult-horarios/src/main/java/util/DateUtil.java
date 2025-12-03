package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateUtil {
    private static final DateTimeFormatter FORMATEADOR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String format(LocalDate date) {
        if (date == null) return "";
        return date.format(FORMATEADOR);
    }

    public static LocalDate parse(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(dateString, FORMATEADOR);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha inválida: " + dateString);
        }
    }

    public static boolean isValid(String dateString) {
        try {
            parse(dateString);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}