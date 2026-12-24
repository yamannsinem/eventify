package com.eventify.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public record AddressTable(List<Row> rows) {

    public record Row(String method, List<Pattern> paths, String text) {
    }

    private static final Pattern CODE = Pattern.compile("`([^`]+)`");
    private static final Pattern METHOD_AND_PATH = Pattern.compile("^(GET|POST)\\s+(/\\S*)$");
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{[^}]+}");

    public static AddressTable parse(String requirements) {
        int start = requirements.indexOf("## Adresler");
        String section = start < 0 ? "" : requirements.substring(start);
        List<Row> rows = new ArrayList<>();
        for (String line : section.split("\n")) {
            if (!line.startsWith("| `")) {
                continue;
            }
            String firstCell = line.split("\\|")[1];
            String method = null;
            List<Pattern> paths = new ArrayList<>();
            Matcher code = CODE.matcher(firstCell);
            while (code.find()) {
                String value = code.group(1).trim();
                Matcher methodAndPath = METHOD_AND_PATH.matcher(value);
                if (methodAndPath.matches()) {
                    method = methodAndPath.group(1);
                    paths.add(toPattern(methodAndPath.group(2)));
                } else if (value.startsWith("/") && method != null) {
                    paths.add(toPattern(value));
                }
            }
            if (method != null) {
                rows.add(new Row(method, paths, line.trim()));
            }
        }
        return new AddressTable(rows);
    }

    public String rowsFor(String method, String path) {
        String clean = path.split("\\?")[0];
        String found = rows.stream()
                .filter(row -> row.method().equals(method)
                        && row.paths().stream().anyMatch(pattern -> pattern.matcher(clean).matches()))
                .map(Row::text)
                .collect(Collectors.joining(" "));
        return found.isEmpty() ? "tabloda bu adres için satır yok" : found;
    }

    private static Pattern toPattern(String path) {
        String clean = path.split("\\?")[0];
        StringBuilder regex = new StringBuilder();
        Matcher placeholder = PLACEHOLDER.matcher(clean);
        int last = 0;
        while (placeholder.find()) {
            regex.append(Pattern.quote(clean.substring(last, placeholder.start()))).append("[^/]+");
            last = placeholder.end();
        }
        regex.append(Pattern.quote(clean.substring(last)));
        return Pattern.compile(regex.toString());
    }
}
