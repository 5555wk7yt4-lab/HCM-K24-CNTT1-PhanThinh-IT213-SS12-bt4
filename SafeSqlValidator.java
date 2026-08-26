package com.example.demo;

import java.util.regex.Matcher;

import java.util.regex.Pattern;

public class SafeSqlValidator {

    private static final Pattern FORBIDDEN_KEYWORDS_PATTERN = Pattern.compile(
            "\\b(DROP|DELETE|UPDATE|INSERT|ALTER|TRUNCATE|GRANT|REVOKE|EXEC)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern FORBIDDEN_CHARS_PATTERN = Pattern.compile(
            "--|/\\*|\\*/|;"
    );

    private static final Pattern LIMIT_PATTERN = Pattern.compile(
            "\\bLIMIT\\s+(\\d+)",
            Pattern.CASE_INSENSITIVE
    );

    public static String validateAndSanitize(String rawSql) {
        if (rawSql == null) {
            throw new SecurityException("Câu lệnh SQL không được để trống.");
        }

        String trimmed = rawSql.trim();

        // Quy tắc 1: Chỉ chấp nhận SELECT
        if (!trimmed.toUpperCase().startsWith("SELECT")) {
            throw new SecurityException("Chỉ cho phép thực thi câu lệnh SELECT tra cứu dữ liệu.");
        }

        // Quy tắc 2: Lọc ký tự nguy hiểm
        Matcher charMatcher = FORBIDDEN_CHARS_PATTERN.matcher(trimmed);
        if (charMatcher.find()) {
            throw new SecurityException("Phát hiện ký tự nguy hiểm bị cấm: " + charMatcher.group());
        }

        // Quy tắc 2: Lọc từ khóa phá hoại
        Matcher keywordMatcher = FORBIDDEN_KEYWORDS_PATTERN.matcher(trimmed);
        if (keywordMatcher.find()) {
            throw new SecurityException("Phát hiện từ khóa SQL nguy hiểm bị cấm: " + keywordMatcher.group().toUpperCase());
        }

        // Quy tắc 3: Tự động cưỡng chế LIMIT 100
        Matcher limitMatcher = LIMIT_PATTERN.matcher(trimmed);
        if (limitMatcher.find()) {
            int limitVal = Integer.parseInt(limitMatcher.group(1));
            if (limitVal > 100) {
                return trimmed.replaceAll("(?i)\\bLIMIT\\s+\\d+", "LIMIT 100");
            } else {
                return trimmed;
            }
        } else {
            return trimmed + " LIMIT 100";
        }
    }
}