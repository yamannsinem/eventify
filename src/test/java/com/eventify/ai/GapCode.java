package com.eventify.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

final class GapCode {

    record Snippet(String annotated, String plain, int lineCount, int sourceLineCount) {
    }

    private static final Pattern CLASS_LINE = Pattern.compile("^(public\\s+)?(final\\s+)?(abstract\\s+)?(class|record|interface|enum)\\s+\\w+");
    private static final Pattern CONSTANT = Pattern.compile("^    (public |protected |private )?static final .*;$");
    private static final Pattern ANNOTATION = Pattern.compile("^    @.*");
    private static final Pattern STRING = Pattern.compile("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])'");
    private static final Pattern LOCAL_CALL = Pattern.compile("(?<![.\\w])([a-z]\\w*)\\s*\\(");
    private static final Set<String> KEYWORDS = Set.of("if", "for", "while", "switch", "catch", "return", "synchronized", "super", "this");

    private GapCode() {
    }

    static Snippet extract(String source, CoverageReport.ClassGap gap) {
        String[] lines = source.replace("\r\n", "\n").split("\n", -1);
        Map<Integer, String> marks = gap.lineMarks();
        TreeSet<Integer> keep = new TreeSet<>();
        for (int i = 0; i < lines.length; i++) {
            if (CLASS_LINE.matcher(lines[i]).find()) {
                keep.add(i);
                for (int above = i - 1; above >= 0 && lines[above].startsWith("@"); above--) {
                    keep.add(above);
                }
            } else if (CONSTANT.matcher(lines[i]).matches()) {
                keep.add(i);
            }
        }
        for (CoverageReport.MethodGap method : gap.methods()) {
            String name = method.name().equals("<init>") ? gap.simpleName() : method.name();
            for (int[] range : declarations(lines, name)) {
                boolean marked = IntStream.rangeClosed(range[0], range[1]).anyMatch(i -> marks.containsKey(i + 1));
                boolean holdsStart = method.line() > 0 && method.line() - 1 >= range[0] && method.line() - 1 <= range[1];
                if (marked || holdsStart) {
                    IntStream.rangeClosed(range[0], range[1]).forEach(keep::add);
                }
            }
        }
        Set<String> called = new TreeSet<>();
        for (int index : List.copyOf(keep)) {
            Matcher call = LOCAL_CALL.matcher(STRING.matcher(lines[index]).replaceAll("\"\""));
            while (call.find()) {
                if (!KEYWORDS.contains(call.group(1))) {
                    called.add(call.group(1));
                }
            }
        }
        for (String name : called) {
            for (int[] range : declarations(lines, name)) {
                if (!keep.contains(range[1])) {
                    IntStream.rangeClosed(range[0], range[1]).forEach(keep::add);
                }
            }
        }
        StringBuilder annotated = new StringBuilder();
        StringBuilder plain = new StringBuilder();
        int previous = -2;
        for (int index : keep) {
            if (previous >= 0 && index > previous + 1) {
                annotated.append("     …\n");
                plain.append('\n');
            }
            annotated.append(String.format("%4d %s %s%n", index + 1, marks.getOrDefault(index + 1, " "), lines[index]));
            plain.append(lines[index]).append('\n');
            previous = index;
        }
        return new Snippet(annotated.toString().replace("\r\n", "\n").stripTrailing(), plain.toString(), keep.size(), lines.length);
    }

    static List<int[]> declarations(String[] lines, String name) {
        Pattern declaration = Pattern.compile("^    (?!return\\b)(?:[\\w<>\\[\\],.?@]+\\s+)*" + Pattern.quote(name) + "\\s*\\(");
        List<int[]> ranges = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            if (!declaration.matcher(lines[i]).find()) {
                continue;
            }
            int start = i;
            while (start > 0 && ANNOTATION.matcher(lines[start - 1]).matches()) {
                start--;
            }
            ranges.add(new int[]{start, end(lines, i)});
        }
        return ranges;
    }

    private static int end(String[] lines, int from) {
        int depth = 0;
        boolean opened = false;
        for (int i = from; i < lines.length; i++) {
            String code = STRING.matcher(lines[i]).replaceAll("\"\"");
            for (char c : code.toCharArray()) {
                if (c == '{') {
                    depth++;
                    opened = true;
                } else if (c == '}') {
                    depth--;
                }
            }
            if (opened && depth <= 0) {
                return i;
            }
            if (!opened && code.stripTrailing().endsWith(";")) {
                return i;
            }
        }
        return lines.length - 1;
    }
}
