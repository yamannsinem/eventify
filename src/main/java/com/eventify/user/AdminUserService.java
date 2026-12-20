package com.eventify.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public User changeRole(Long userId, Role newRole, String actingAdminEmail) {
        User user = findById(userId);
        ensureNotSelf(user, actingAdminEmail);
        user.setRole(newRole);
        return userRepository.save(user);
    }

    @Transactional
    public User setLocked(Long userId, boolean locked, String actingAdminEmail) {
        User user = findById(userId);
        ensureNotSelf(user, actingAdminEmail);
        user.setLocked(locked);
        return userRepository.save(user);
    }

    private User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    private void ensureNotSelf(User user, String actingAdminEmail) {
        if (user.getEmail().equalsIgnoreCase(actingAdminEmail)) {
            throw new SelfModificationException();
        }
    }
}
