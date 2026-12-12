package org.example.util;

/** Contains the name conversion method. */
public class Util {
    /**
     * Converts each space-separated word to title case.
     * @param str the text to convert
     * @return the converted text, or null if the input is null
     */
    public static String toTitleCase(String str) {
        if (str == null) {
            return null;
        }
        String result = "";
        String[] words = str.split(" ");
        for (String word : words) {
            if (!word.isEmpty()) {
                if (!result.isEmpty()) {
                    result += " ";
                }
                result += word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
            }
        }
        return result;
    }
}
