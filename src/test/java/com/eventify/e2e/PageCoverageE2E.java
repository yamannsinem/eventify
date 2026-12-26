package com.eventify.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

@Order(Integer.MAX_VALUE)
@DisplayName("E2E sayfa kapsamı kontrolü")
class PageCoverageE2E extends E2ETestBase {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    @Test
    @DisplayName("Uygulamadaki her sayfa en az bir E2E testinde açılıyor")
    void everyPage_isVisitedByAnE2ETest() throws IOException {
        assumeFalse(PageVisitRecorder.VISITED.isEmpty(), "Bu kontrol diğer E2E testlerinden sonra çalışmalı");

        Set<String> pages = pages();
        Set<String> missing = new TreeSet<>(pages);
        missing.removeAll(PageVisitRecorder.VISITED);

        String report = pages.stream()
                .map(page -> "| `GET " + page + "` | " + (missing.contains(page) ? "❌ E2E testi yok" : "✅") + " |")
                .collect(Collectors.joining("\n",
                        "# E2E sayfa kapsamı\n\n" + (pages.size() - missing.size()) + " / " + pages.size()
                                + " sayfa en az bir E2E testinde açıldı.\n\n| Sayfa | Durum |\n|---|---|\n", "\n"));
        Files.writeString(Path.of("target", "e2e-sayfa-kapsami.md"), report, StandardCharsets.UTF_8);

        assertTrue(missing.isEmpty(), "E2E testi olmayan sayfalar: " + String.join(", ", missing));
    }

    private Set<String> pages() {
        Set<String> pages = new TreeSet<>();
        handlerMapping.getHandlerMethods().forEach((info, method) -> {
            boolean ours = method.getBeanType().getPackageName().startsWith("com.eventify");
            boolean json = AnnotatedElementUtils.hasAnnotation(method.getBeanType(), ResponseBody.class)
                    || method.hasMethodAnnotation(ResponseBody.class);
            Set<RequestMethod> methods = info.getMethodsCondition().getMethods();
            if (ours && !json && (methods.isEmpty() || methods.contains(RequestMethod.GET))) {
                pages.addAll(info.getPatternValues());
            }
        });
        return pages;
    }
}
