package com.eventify.ai.generated;

import com.eventify.user.AvatarService;
import com.eventify.user.UserAvatarRepository;
import com.eventify.user.UserNotFoundException;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@Tag("AI")
@DisplayName("AI kapsam testi: AvatarService")
class AvatarServiceAiTest {

    @Mock
    private UserAvatarRepository avatarRepository;

    @Mock
    private UserRepository userRepository;

    private AvatarService avatarService;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-22T09:00:00Z"), ZoneId.of("Europe/Istanbul"));

    @BeforeEach
    void setUp() {
        avatarService = new AvatarService(avatarRepository, userRepository, clock);
    }

    @Test
    @DisplayName("Veri null olduğunda detectType null döner")
    @Tag("F-22")
    void detectType_nullData_returnsNull() {
        String result = AvatarService.detectType(null);
        assertNull(result);
    }

    @Test
    @DisplayName("RIFF başlığı olup WEBP olmayan veride detectType null döner")
    @Tag("F-22")
    void detectType_riffWithoutWebp_returnsNull() {
        byte[] data = new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'N', 'O', 'P', 'E'};
        String result = AvatarService.detectType(data);
        assertNull(result);
    }

    @Test
    @DisplayName("Tanımlı resim formatlarına uymayan veride detectType null döner")
    @Tag("F-22")
    void detectType_unknownFormat_returnsNull() {
        byte[] data = new byte[]{1, 2, 3, 4, 5};
        String result = AvatarService.detectType(data);
        assertNull(result);
    }

    @Test
    @DisplayName("Kullanıcı bulunamadığında user metodu UserNotFoundException fırlatır")
    @Tag("F-22")
    void user_emailNotFound_throwsUserNotFoundException() {
        String email = "bilinmeyen@eventify.local";
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> ReflectionTestUtils.invokeMethod(avatarService, "user", email));
    }
}
