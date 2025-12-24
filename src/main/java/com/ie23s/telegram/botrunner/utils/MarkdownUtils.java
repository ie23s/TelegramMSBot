package com.ie23s.telegram.botrunner.utils;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class MarkdownUtils {
    private MarkdownUtils() {
    }

    public static String sterilizeMarkdown(Object s) {
        String str = String.valueOf(s == null ? "" : s);
        return str.replaceAll(
                "([_\\*\\[\\]\\(\\)~`>#+\\-=\\|\\{\\}\\.\\!\\\\])",
                "\\\\$1"
        );
    }

    public static String quoteLines(String s) {
        String str = (s == null) ? "" : s;

        if (!str.isEmpty()) {
            return Arrays.stream(str.split("\\R", -1))
                    .map(line -> ">" + line)
                    .collect(Collectors.joining("\n"));
        }

        return ">";
    }
}
