package com.eventify.unit;

import com.eventify.user.AvatarException;
import com.eventify.user.AvatarService;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserAvatar;
import com.eventify.user.UserAvatarRepository;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("AvatarService birim testleri")
class AvatarServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 2, 12, 0);
    private static final String EMAIL = "ayse@mail.com";

    @Mock
    private UserAvatarRepository avatarRepository;

    @Mock
    private UserRepository userRepository;

    private AvatarService service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new AvatarService(avatarRepository, userRepository, Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL));
        user = new User("Ayşe Yılmaz", EMAIL, "hash", Role.USER);
        ReflectionTestUtils.setField(user, "id", 4L);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(user));
        when(avatarRepository.save(any(UserAvatar.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @ParameterizedTest(name = "{0} başlıklı dosya {1} olarak kaydedilir")
    @CsvSource({
            "ffd8ffe000104a464946, image/jpeg",
            "89504e470d0a1a0a0000, image/png",
            "524946461a00000057454250, image/webp"
    })
    @DisplayName("Fotoğrafın türü uzantıdan değil dosyanın ilk baytlarından anlaşılır")
    @Tag("F-22")
    void upload_detectsTypeFromContent(String header, String expectedType) {
        UserAvatar avatar = service.upload(EMAIL, HexFormat.of().parseHex(header));

        assertEquals(expectedType, avatar.getContentType());
        assertSame(user, avatar.getUser());
        assertEquals(NOW, avatar.getUpdatedAt());
    }

    @Test
    @DisplayName("Boş, 2 MB'tan büyük ya da resim olmayan dosya (SVG dahil) kaydedilmez")
    @Tag("F-22")
    void upload_rejectsEmptyTooLargeOrNonImage() {
        byte[] tooLarge = Arrays.copyOf(HexFormat.of().parseHex("ffd8ffe0"), UserAvatar.MAX_BYTES + 1);
        byte[] svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8);

        assertEquals("Yüklemek için bir fotoğraf seç.", assertThrows(AvatarException.class, () -> service.upload(EMAIL, new byte[0])).getMessage());
        assertEquals("Fotoğraf en fazla 2 MB olabilir.", assertThrows(AvatarException.class, () -> service.upload(EMAIL, tooLarge)).getMessage());
        assertThrows(AvatarException.class, () -> service.upload(EMAIL, svg));
        assertNull(AvatarService.detectType(svg));
        verify(avatarRepository, never()).save(any());
    }

    @Test
    @DisplayName("Yeni fotoğraf eskisinin yerine yazılır, ikinci kayıt açılmaz")
    @Tag("F-22")
    void upload_replacesExistingPhoto() {
        UserAvatar existing = new UserAvatar(user, "image/png", HexFormat.of().parseHex("89504e470d0a1a0a"), NOW.minusDays(3));
        when(avatarRepository.findByUserId(4L)).thenReturn(Optional.of(existing));

        UserAvatar saved = service.upload(EMAIL, HexFormat.of().parseHex("ffd8ffe000104a46"));

        assertSame(existing, saved);
        assertEquals("image/jpeg", saved.getContentType());
        assertEquals(NOW, saved.getUpdatedAt());
        assertTrue(saved.getData().length == 8);
    }
}
