package com.ie23s.telegram.botrunner.plugins.commands.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class CmdParser {

    /**
     * Splits input into command + args by whitespace.
     * Trims ends, collapses multiple spaces/tabs/newlines between tokens.
     * Returns null if input is null/blank.
     */
    public static Parsed splitCommandAndArgs(String input) {
        if (input == null) return null;

        String s = input.trim();
        if (s.isEmpty()) return null;

        // Split by 1+ whitespace. Multiple spaces are ignored.
        String[] parts = s.trim().split("\\s+");

        String command = parts[0].toLowerCase();
        List<String> args = new ArrayList<>(Math.max(0, parts.length - 1));
        args.addAll(Arrays.asList(parts).subList(1, parts.length));

        return new Parsed(command, args);
    }

    public static final class Parsed {
        public final String command;
        public final List<String> args;

        public Parsed(String command, List<String> args) {
            this.command = command;
            this.args = args;
        }
    }
}
