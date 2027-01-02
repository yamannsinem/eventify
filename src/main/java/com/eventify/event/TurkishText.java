package com.eventify.event;

import java.util.Locale;

public final class TurkishText {

    public static final String UPPER_AND_SPECIAL = "ÇĞIİÖŞÜÂÎÛçğıöşüâîû";
    public static final String PLAIN = "cgiiosuaiucgiosuaiu";

    private static final Locale TURKISH = Locale.forLanguageTag("tr-TR");

    private TurkishText() {
    }

    public static String key(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        for (char c : value.trim().toLowerCase(TURKISH).toCharArray()) {
            result.append(switch (c) {
                case 'ç' -> 'c';
                case 'ğ' -> 'g';
                case 'ı', 'î' -> 'i';
                case 'ö' -> 'o';
                case 'ş' -> 's';
                case 'ü', 'û' -> 'u';
                case 'â' -> 'a';
                default -> c;
            });
        }
        return result.toString();
    }

    public static boolean sameName(String first, String second) {
        return key(first).equals(key(second));
    }
}
