package ir.trader.journal;

/** Locale-tolerant numeric parsing for Persian/Arabic Android keyboards. */
public final class NativeNumberParser {
    private NativeNumberParser() { }

    public static String normalize(String input) {
        if (input == null || input.isEmpty()) return "";
        StringBuilder out = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (ch >= '\u06F0' && ch <= '\u06F9') {
                out.append((char) ('0' + ch - '\u06F0'));
            } else if (ch >= '\u0660' && ch <= '\u0669') {
                out.append((char) ('0' + ch - '\u0660'));
            } else if (ch == '\u066B') {
                out.append('.');
            } else if (ch == '\u066C' || Character.isWhitespace(ch) || ch == '\u00A0') {
                // Arabic thousands separator and grouping whitespace.
            } else if (ch == '\u2212') {
                out.append('-');
            } else {
                out.append(ch);
            }
        }
        return out.toString().trim();
    }

    /** Returns null for blank, malformed, NaN or infinite input. */
    public static Double parse(String input) {
        String normalized = normalize(input);
        if (normalized.isEmpty()) return null;
        try {
            double value = Double.parseDouble(normalized);
            return Double.isFinite(value) ? value : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /** Optional non-negative field: blank means use the caller's default. */
    public static Double parseOptionalNonNegative(String input) {
        if (normalize(input).isEmpty()) return 0d;
        Double value = parse(input);
        return value != null && value >= 0 ? value : null;
    }
}
