package com.eventify.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Optional;

@Service
public class AvatarService {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] RIFF = {'R', 'I', 'F', 'F'};
    private static final byte[] WEBP = {'W', 'E', 'B', 'P'};

    private final UserAvatarRepository avatarRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public AvatarService(UserAvatarRepository avatarRepository, UserRepository userRepository, Clock clock) {
        this.avatarRepository = avatarRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    public static String detectType(byte[] data) {
        if (data == null) {
            return null;
        }
        if (startsWith(data, JPEG, 0)) {
            return "image/jpeg";
        }
        if (startsWith(data, PNG, 0)) {
            return "image/png";
        }
        if (startsWith(data, RIFF, 0) && startsWith(data, WEBP, 8)) {
            return "image/webp";
        }
        return null;
    }

    @Transactional
    public UserAvatar upload(String email, byte[] data) {
        if (data == null || data.length == 0) {
            throw new AvatarException("Yüklemek için bir fotoğraf seç.");
        }
        if (data.length > UserAvatar.MAX_BYTES) {
            throw new AvatarException("Fotoğraf en fazla 2 MB olabilir.");
        }
        String type = detectType(data);
        if (type == null) {
            throw new AvatarException("Yalnızca JPG, PNG ya da WebP fotoğraf yükleyebilirsin.");
        }
        User user = user(email);
        LocalDateTime now = LocalDateTime.now(clock);
        UserAvatar avatar = avatarRepository.findByUserId(user.getId())
                .map(existing -> {
                    existing.replace(type, data, now);
                    return existing;
                })
                .orElseGet(() -> new UserAvatar(user, type, data, now));
        return avatarRepository.save(avatar);
    }

    @Transactional
    public void remove(String email) {
        avatarRepository.deleteByUserId(user(email).getId());
    }

    @Transactional(readOnly = true)
    public Optional<UserAvatar> find(String email) {
        return userRepository.findByEmailIgnoreCase(email).flatMap(user -> avatarRepository.findByUserId(user.getId()));
    }

    @Transactional(readOnly = true)
    public Long version(String email) {
        return avatarRepository.findUpdatedAtByUserEmail(email)
                .map(time -> time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                .orElse(null);
    }

    private User user(String email) {
        return userRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new UserNotFoundException(email));
    }

    private static boolean startsWith(byte[] data, byte[] prefix, int offset) {
        return data.length >= offset + prefix.length
                && Arrays.equals(data, offset, offset + prefix.length, prefix, 0, prefix.length);
    }
}
