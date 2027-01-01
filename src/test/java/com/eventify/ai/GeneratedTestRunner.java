package com.eventify.ai;

import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

final class GeneratedTestRunner {

    static final String PACKAGE = "com.eventify.ai.generated";
    private static final int TIMEOUT_SECONDS = 60;

    record Result(boolean compiled, long found, long succeeded, String problems) {

        boolean passed() {
            return compiled && found > 0 && succeeded == found;
        }
    }

    private final Path workDir;
    private int attempt;

    GeneratedTestRunner(Path workDir) {
        this.workDir = workDir;
    }

    Result check(String className, String source) throws Exception {
        attempt++;
        Path output = workDir.resolve("classes-" + attempt);
        Path sourceFile = workDir.resolve("src-" + attempt).resolve(PACKAGE.replace('.', '/')).resolve(className + ".java");
        Files.createDirectories(output);
        Files.createDirectories(sourceFile.getParent());
        Files.writeString(sourceFile, source, StandardCharsets.UTF_8);

        String errors = compile(sourceFile, output, source);
        if (errors != null) {
            return new Result(false, 0, 0, errors);
        }
        Result first = run(className, output);
        if (!first.passed()) {
            return first;
        }
        Result second = run(className, output);
        return second.passed() ? second : new Result(true, second.found(), second.succeeded(),
                "Test ilk çalıştırmada geçti, ikinci çalıştırmada başarısız oldu (kararsız test):\n" + second.problems());
    }

    static String classpath() {
        String surefire = System.getProperty("surefire.test.class.path");
        return surefire != null && !surefire.isBlank() ? surefire : System.getProperty("java.class.path");
    }

    private String compile(Path sourceFile, Path output, String source) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("Java derleyicisi bulunamadı, testler JDK ile çalıştırılmalı");
        }
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager files = compiler.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
            List<String> options = List.of("-classpath", classpath(), "-d", output.toString(),
                    "-encoding", "UTF-8", "-proc:none", "-parameters", "-nowarn");
            boolean ok = compiler.getTask(null, files, diagnostics, options, null,
                    files.getJavaFileObjects(sourceFile.toFile())).call();
            if (ok) {
                return null;
            }
        }
        String[] lines = source.split("\n", -1);
        return diagnostics.getDiagnostics().stream()
                .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
                .limit(15)
                .map(diagnostic -> {
                    long line = diagnostic.getLineNumber();
                    String code = line > 0 && line <= lines.length ? lines[(int) line - 1].strip() : "";
                    return "- satır " + line + ": " + diagnostic.getMessage(Locale.ROOT) + (code.isEmpty() ? "" : "\n  `" + code + "`");
                })
                .collect(Collectors.joining("\n"));
    }

    private Result run(String className, Path output) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        try (URLClassLoader loader = new URLClassLoader(new URL[]{output.toUri().toURL()}, getClass().getClassLoader())) {
            Class<?> testClass = loader.loadClass(PACKAGE + "." + className);
            Future<TestExecutionSummary> future = executor.submit(() -> {
                Thread.currentThread().setContextClassLoader(loader);
                LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                        .selectors(selectClass(testClass)).build();
                Launcher launcher = LauncherFactory.create();
                SummaryGeneratingListener listener = new SummaryGeneratingListener();
                launcher.execute(request, listener);
                return listener.getSummary();
            });
            TestExecutionSummary summary = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            List<String> problems = new ArrayList<>();
            summary.getFailures().stream().limit(10).forEach(failure -> problems.add(
                    "- " + failure.getTestIdentifier().getDisplayName() + ": " + describe(failure.getException())));
            return new Result(true, summary.getTestsFoundCount(), summary.getTestsSucceededCount(), String.join("\n", problems));
        } catch (TimeoutException e) {
            return new Result(true, 1, 0, "Testler " + TIMEOUT_SECONDS + " saniyede bitmedi.");
        } finally {
            executor.shutdownNow();
            Thread.currentThread().setContextClassLoader(previous);
        }
    }

    private static String describe(Throwable error) {
        String frames = Arrays.stream(error.getStackTrace())
                .filter(frame -> frame.getClassName().startsWith("com.eventify"))
                .limit(4)
                .map(frame -> frame.getClassName().substring(frame.getClassName().lastIndexOf('.') + 1)
                        + "." + frame.getMethodName() + ":" + frame.getLineNumber())
                .collect(Collectors.joining(" ← "));
        String message = error.getClass().getSimpleName() + ": " + String.valueOf(error.getMessage()).strip();
        if (message.length() > 700) {
            message = message.substring(0, 700) + " …";
        }
        return message + (frames.isEmpty() ? "" : " [" + frames + "]");
    }
}
