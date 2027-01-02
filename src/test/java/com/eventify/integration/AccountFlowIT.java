package com.eventify.integration;

import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Profil ve şifre entegrasyon testleri (F-03, F-04)")
class AccountFlowIT {

    private static final String EMAIL = "ayse@mail.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        userRepository.save(new User("Ayşe Yılmaz", EMAIL, passwordEncoder.encode("Eski1234"), Role.USER));
    }

    @Test
    @DisplayName("F-03: Ad soyad güncellenir ve veritabanına yazılır")
    @Tag("F-03")
    void updateProfile_changesName() throws Exception {
        mockMvc.perform(post("/me/profile").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("fullName", "Ayşe Kaya")
                        .param("email", EMAIL))
                .andExpect(redirectedUrl("/me/profile"));

        assertEquals("Ayşe Kaya", userRepository.findByEmailIgnoreCase(EMAIL).orElseThrow().getFullName());
    }

    @Test
    @DisplayName("F-04: Mevcut şifre doğruysa şifre değişir")
    @Tag("F-04")
    void changePassword_success() throws Exception {
        mockMvc.perform(post("/me/password").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("currentPassword", "Eski1234")
                        .param("newPassword", "Yeni5678")
                        .param("confirmNewPassword", "Yeni5678"))
                .andExpect(redirectedUrl("/me/password"));

        String hash = userRepository.findByEmailIgnoreCase(EMAIL).orElseThrow().getPasswordHash();
        assertTrue(passwordEncoder.matches("Yeni5678", hash));
    }

    @Test
    @DisplayName("Profil fotoğrafı yüklenir, menüde görünür, sahibine resim olarak döner ve kaldırılır")
    @Tag("F-22")
    void avatar_uploadShowRemove() throws Exception {
        byte[] png = Files.readAllBytes(Path.of("src/test/resources/test-avatar.png"));

        mockMvc.perform(multipart("/me/avatar").file(new MockMultipartFile("photo", "ben.png", "image/png", png))
                        .with(user(EMAIL).roles("USER")).with(csrf()))
                .andExpect(redirectedUrl("/me/profile"))
                .andExpect(flash().attribute("success", "Profil fotoğrafın güncellendi."));

        mockMvc.perform(get("/me/avatar").with(user(EMAIL).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(png));
        mockMvc.perform(get("/me").with(user(EMAIL).roles("USER")))
                .andExpect(content().string(containsString("id=\"nav-avatar\"")));

        mockMvc.perform(post("/me/avatar/remove").with(user(EMAIL).roles("USER")).with(csrf()))
                .andExpect(redirectedUrl("/me/profile"));
        mockMvc.perform(get("/me/avatar").with(user(EMAIL).roles("USER")))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Resim olmayan dosya reddedilir; telefon biçimi doğrulanır, kaydedilir ve organizatör başvurusunda hazır gelir")
    @Tag("F-22")
    void avatarRejectsNonImage_andPhoneIsValidated() throws Exception {
        byte[] svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8);
        mockMvc.perform(multipart("/me/avatar").file(new MockMultipartFile("photo", "ben.png", "image/png", svg))
                        .with(user(EMAIL).roles("USER")).with(csrf()))
                .andExpect(redirectedUrl("/me/profile"))
                .andExpect(flash().attribute("avatarError", "Yalnızca JPG, PNG ya da WebP fotoğraf yükleyebilirsin."));
        mockMvc.perform(get("/me/avatar").with(user(EMAIL).roles("USER")))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/me/profile").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("fullName", "Ayşe Yılmaz").param("email", EMAIL).param("phone", "12345"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Telefonu 05xx xxx xx xx biçiminde yaz")));

        mockMvc.perform(post("/me/profile").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("fullName", "Ayşe Yılmaz").param("email", EMAIL).param("phone", "0555 123 45 67"))
                .andExpect(redirectedUrl("/me/profile"));
        assertEquals("0555 123 45 67", userRepository.findByEmailIgnoreCase(EMAIL).orElseThrow().getPhone());

        mockMvc.perform(get("/me/organizer-application").with(user(EMAIL).roles("USER")))
                .andExpect(content().string(containsString("value=\"0555 123 45 67\"")));
    }

    @Test
    @DisplayName("F-03: Hatalı profil formu sayfada kalır, başka hesabın e-postası reddedilir, e-posta değişince yeniden giriş istenir")
    @Tag("F-03")
    void updateProfile_errors_andEmailChangeLogsOut() throws Exception {
        userRepository.save(new User("Ali Demir", "ali@mail.com", passwordEncoder.encode("Sifre1234"), Role.USER));

        mockMvc.perform(post("/me/profile").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("fullName", "").param("email", EMAIL))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ad soyad boş bırakılamaz")));

        mockMvc.perform(post("/me/profile").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("fullName", "Ayşe Yılmaz").param("email", "ali@mail.com"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bu e-posta adresi başka bir hesapta kullanılıyor")));

        mockMvc.perform(post("/me/profile").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("fullName", "Ayşe Yılmaz").param("email", "ayse.yeni@mail.com"))
                .andExpect(redirectedUrl("/login?emailChanged"));
        assertTrue(userRepository.findByEmailIgnoreCase("ayse.yeni@mail.com").isPresent());
    }

    @ParameterizedTest(name = "{3}")
    @CsvSource({
            "Yanlis99, Yeni5678, Yeni5678, Mevcut şifren hatalı",
            "Eski1234, Yeni5678, Yeni9999, Yeni şifreler eşleşmiyor",
            "Eski1234, Eski1234, Eski1234, Yeni şifre eskisiyle aynı olamaz",
            "Eski1234, kisa, kisa, 8 ile 64 karakter"
    })
    @DisplayName("F-04: Yanlış mevcut şifre, eşleşmeyen tekrar, aynı şifre ve kısa şifre formda hata olarak gösterilir")
    @Tag("F-04")
    void changePassword_errorsShownOnForm(String current, String next, String confirm, String message) throws Exception {
        mockMvc.perform(post("/me/password").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("currentPassword", current)
                        .param("newPassword", next)
                        .param("confirmNewPassword", confirm))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(message)));

        assertTrue(passwordEncoder.matches("Eski1234", userRepository.findByEmailIgnoreCase(EMAIL).orElseThrow().getPasswordHash()));
    }
}
