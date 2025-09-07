package com.example.codebuddypro.rules.commentary.util;

import java.util.List;

public final class Strings {
    private Strings() {}

    public static String preview(List<String> xs, int n) {
        if (xs == null || xs.isEmpty()) return "";
        if (xs.size() <= n) return String.join(", ", xs);
        return String.join(", ", xs.subList(0, n)) + " …";
    }
}
