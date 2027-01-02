package com.eventify.ai.generated;

import com.eventify.common.web.UploadLimitAdvice;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@Tag("AI")
@DisplayName("AI kapsam testi: UploadLimitAdvice")
class UploadLimitAdviceAiTest {

    @Test
    @DisplayName("Yükleme limiti aşıldığında avatar hatası flash attribute olarak eklenir ve profil sayfasına yönlendirilir")
    @Tag("F-22")
    void tooLarge_exceededLimit_redirectsWithFlashAttribute() {
        UploadLimitAdvice advice = new UploadLimitAdvice();
        RedirectAttributes redirectAttributes = new RedirectAttributesModelMap();

        String viewName = advice.tooLarge(redirectAttributes);

        assertEquals("redirect:/me/profile", viewName);
        assertEquals("Fotoğraf en fazla 2 MB olabilir.", redirectAttributes.getFlashAttributes().get("avatarError"));
    }
}
