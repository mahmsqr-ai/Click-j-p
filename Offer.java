package com.mahmoud.autoaccept;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** استخراج المبلغ والدقائق من نص الشاشة */
public class Offer {
    private static final String NUM = "(\\d+(?:\\.\\d+)?)";
    private static final String CUR = "(?:JOD|JD|د\\.\\s?[أا]\\.?|دينار)";
    private static final Pattern PRICE = Pattern.compile(
            NUM + "\\s*" + CUR + "|" + CUR + "\\s*" + NUM, Pattern.CASE_INSENSITIVE);
    private static final Pattern MINUTES = Pattern.compile(
            NUM + "\\s*(?:دقيقة|دقيقه|دقائق|دقايق|mins?\\b|د(?![.\\p{L}]))", Pattern.CASE_INSENSITIVE);

    static String normalize(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c >= '٠' && c <= '٩') b.append((char) ('0' + c - '٠'));
            else if (c >= '۰' && c <= '۹') b.append((char) ('0' + c - '۰'));
            else if (c == '٫' || c == ',') b.append('.');
            else if (c != '\u200f' && c != '\u200e') b.append(c);
        }
        return b.toString();
    }

    static Double price(String text) { return first(PRICE, text); }
    static Double minutes(String text) { return first(MINUTES, text); }

    private static Double first(Pattern p, String text) {
        Matcher m = p.matcher(normalize(text));
        if (!m.find()) return null;
        for (int i = 1; i <= m.groupCount(); i++)
            if (m.group(i) != null) return Double.parseDouble(m.group(i));
        return null;
    }
}
