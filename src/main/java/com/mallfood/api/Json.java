package com.mallfood.api;

/**
 * Helper JSON minimal tanpa dependency eksternal.
 * Semua teks dari database WAJIB lewat {@link #str(String)} agar aman.
 */
public final class Json {
    private Json() {
    }

    public static String esc(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '<' -> sb.append("\\u003c");
                case '>' -> sb.append("\\u003e");
                case '&' -> sb.append("\\u0026");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    public static String str(String value) {
        return value == null ? "null" : "\"" + esc(value) + "\"";
    }

    public static String num(Object value) {
        return value == null ? "null" : value.toString();
    }

    public static String bool(boolean value) {
        return value ? "true" : "false";
    }

    public static String error(String message) {
        return "{\"error\":" + str(message) + "}";
    }
}
