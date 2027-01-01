package com.eventify.ai;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class CoverageReport {

    record MethodGap(String name, int line, int missedLines, int totalLines, int missedBranches, int totalBranches) {

        String describe() {
            return name + " (satır " + line + "): " + missedLines + "/" + totalLines + " satır, "
                    + missedBranches + "/" + totalBranches + " dal çalışmadı";
        }
    }

    record ClassGap(String className, String sourcePath, List<MethodGap> methods, Map<Integer, String> lineMarks) {

        int missedLines() {
            return methods.stream().mapToInt(MethodGap::missedLines).sum();
        }

        int missedBranches() {
            return methods.stream().mapToInt(MethodGap::missedBranches).sum();
        }

        String simpleName() {
            return className.substring(className.lastIndexOf('.') + 1);
        }
    }

    private static final Pattern LAMBDA = Pattern.compile("lambda\\$(\\w+)\\$\\d+");
    private static final Pattern ACCESSOR = Pattern.compile("(get|set|is)[A-Z]\\w*");

    private final List<ClassGap> gaps;
    private final double linePercent;
    private final double branchPercent;

    private CoverageReport(List<ClassGap> gaps, double linePercent, double branchPercent) {
        this.gaps = gaps;
        this.linePercent = linePercent;
        this.branchPercent = branchPercent;
    }

    static CoverageReport read(Path xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setExpandEntityReferences(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(xml.toFile());
        Element report = document.getDocumentElement();

        List<ClassGap> gaps = new ArrayList<>();
        for (Element pkg : children(report, "package")) {
            String pkgName = pkg.getAttribute("name");
            if (!pkgName.startsWith("com/eventify/") || pkgName.startsWith("com/eventify/config")) {
                continue;
            }
            Map<String, Map<Integer, String>> marks = new LinkedHashMap<>();
            for (Element source : children(pkg, "sourcefile")) {
                Map<Integer, String> lines = new LinkedHashMap<>();
                for (Element line : children(source, "line")) {
                    int missedInstructions = Integer.parseInt(line.getAttribute("mi"));
                    int coveredInstructions = Integer.parseInt(line.getAttribute("ci"));
                    int missedBranches = Integer.parseInt(line.getAttribute("mb"));
                    int nr = Integer.parseInt(line.getAttribute("nr"));
                    if (missedInstructions > 0 && coveredInstructions == 0) {
                        lines.put(nr, "✗");
                    } else if (missedInstructions > 0 || missedBranches > 0) {
                        lines.put(nr, "◐");
                    }
                }
                marks.put(source.getAttribute("name"), lines);
            }
            for (Element cls : children(pkg, "class")) {
                String name = cls.getAttribute("name");
                if (name.contains("$") || name.endsWith("Exception")) {
                    continue;
                }
                Map<String, MethodGap> methods = new LinkedHashMap<>();
                for (Element method : children(cls, "method")) {
                    MethodGap gap = gap(method);
                    if (gap != null && eligible(gap)) {
                        methods.merge(gap.name(), gap, CoverageReport::combine);
                    }
                }
                if (!methods.isEmpty()) {
                    String sourceName = cls.getAttribute("sourcefilename");
                    gaps.add(new ClassGap(name.replace('/', '.'), "src/main/java/" + pkgName + "/" + sourceName,
                            List.copyOf(methods.values()), marks.getOrDefault(sourceName, Map.of())));
                }
            }
        }
        gaps.sort(Comparator.comparingInt(ClassGap::missedLines).reversed()
                .thenComparing(Comparator.comparingInt(ClassGap::missedBranches).reversed())
                .thenComparing(ClassGap::className));
        return new CoverageReport(gaps, percent(report, "LINE"), percent(report, "BRANCH"));
    }

    List<ClassGap> gaps() {
        return gaps;
    }

    double linePercent() {
        return linePercent;
    }

    double branchPercent() {
        return branchPercent;
    }

    private static MethodGap gap(Element method) {
        String name = method.getAttribute("name");
        if (name.equals("<clinit>")) {
            return null;
        }
        Matcher lambda = LAMBDA.matcher(name);
        if (lambda.matches()) {
            name = lambda.group(1);
        }
        int[] lines = counter(method, "LINE");
        int[] branches = counter(method, "BRANCH");
        if (lines[0] == 0 && branches[0] == 0) {
            return null;
        }
        String line = method.getAttribute("line");
        return new MethodGap(name, line.isEmpty() ? 0 : Integer.parseInt(line),
                lines[0], lines[0] + lines[1], branches[0], branches[0] + branches[1]);
    }

    private static boolean eligible(MethodGap gap) {
        if (gap.missedLines() == 0) {
            return false;
        }
        boolean trivialAccessor = ACCESSOR.matcher(gap.name()).matches() && gap.totalLines() <= 2 && gap.totalBranches() == 0;
        return !trivialAccessor;
    }

    private static MethodGap combine(MethodGap first, MethodGap second) {
        int line = Math.min(positive(first.line()), positive(second.line()));
        return new MethodGap(first.name(), line == Integer.MAX_VALUE ? 0 : line,
                first.missedLines() + second.missedLines(), first.totalLines() + second.totalLines(),
                first.missedBranches() + second.missedBranches(), first.totalBranches() + second.totalBranches());
    }

    private static int positive(int line) {
        return line == 0 ? Integer.MAX_VALUE : line;
    }

    private static int[] counter(Element parent, String type) {
        for (Element counter : children(parent, "counter")) {
            if (counter.getAttribute("type").equals(type)) {
                return new int[]{Integer.parseInt(counter.getAttribute("missed")), Integer.parseInt(counter.getAttribute("covered"))};
            }
        }
        return new int[]{0, 0};
    }

    private static double percent(Element parent, String type) {
        int[] values = counter(parent, type);
        int total = values[0] + values[1];
        return total == 0 ? 100 : 100.0 * values[1] / total;
    }

    private static List<Element> children(Element parent, String tag) {
        List<Element> result = new ArrayList<>();
        NodeList nodes = parent.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node instanceof Element element && element.getTagName().equals(tag)) {
                result.add(element);
            }
        }
        return result;
    }
}
