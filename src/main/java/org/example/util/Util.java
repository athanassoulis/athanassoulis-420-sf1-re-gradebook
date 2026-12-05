package org.example.util;

import java.util.Locale;
import java.util.StringJoiner;

public final class Util {
    private Util() {
    }

    public static String toTitleCase(String str) {
        if (str == null || str.isBlank()) {
            return str == null ? null : "";
        }

        StringJoiner result = new StringJoiner(" ");
        for (String word : str.trim().split(" +")) {
            String first = word.substring(0, 1).toUpperCase(Locale.ROOT);
            String rest = word.substring(1).toLowerCase(Locale.ROOT);
            result.add(first + rest);
        }
        return result.toString();
    }
}
