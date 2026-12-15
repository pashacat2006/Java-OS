package org.library.commands;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class Flags {
    private Flags() {}

    public static String[] splitCommand(String line) {
        var parts = new ArrayList<String>();
        var word = new StringBuilder();
        boolean quoted = false;
        boolean started = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                quoted = !quoted;
                started = true;
            } else if (quoted && ch == '\\' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                word.append('"');
                i++;
            } else if (!quoted && Character.isWhitespace(ch)) {
                if (started) parts.add(word.toString());
                word.setLength(0);
                started = false;
            } else {
                word.append(ch);
                started = true;
            }
        }
        if (quoted) return null;
        if (started) parts.add(word.toString());
        return parts.toArray(String[]::new);
    }

    // Суффикс ? обозначает необязательный флаг. Только -r не требует значения.
    public static Map<String, String> parse(String[] args, String... allowed) {
        Set<String> options = Set.of(allowed);
        Map<String, String> result = new HashMap<>();
        int i = 0;
        while (i < args.length) {
            String arg = args[i++];
            String flag = switch (arg.toLowerCase(Locale.ROOT)) {
                case "-name" -> "-n";
                case "-value" -> "-v";
                case "-type" -> "-t";
                case "-destination" -> "-d";
                case "-recursive" -> "-r";
                default -> arg.toLowerCase(Locale.ROOT);
            };
            if (!flag.startsWith("-") || flag.endsWith("?")
                    || (!options.contains(flag) && !options.contains(flag + "?"))) {
                throw new IllegalArgumentException("Неизвестный аргумент " + arg);
            }
            if (result.containsKey(flag)) {
                throw new IllegalArgumentException("Флаг повторяется: " + flag);
            }
            if (flag.equals("-r")) {
                result.put(flag, "true");
                continue;
            }

            int start = i;
            while (i < args.length && !args[i].startsWith("-")) i++;
            String value = String.join(" ", java.util.Arrays.copyOfRange(args, start, i));
            if (start == i || (!flag.equals("-v") && value.isBlank())) {
                throw new IllegalArgumentException("Укажите значение для " + flag);
            }
            result.put(flag, value);
        }
        for (String flag : allowed) {
            if (!flag.endsWith("?") && !result.containsKey(flag)) {
                throw new IllegalArgumentException("Укажите флаг " + flag);
            }
        }
        return result;
    }
}
