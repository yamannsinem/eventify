package com.eventify.user;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final AuditService auditService;

    public AdminUserService(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public User changeRole(Long userId, Role newRole, String actingAdminEmail) {
        User user = findById(userId);
        ensureNotSelf(user, actingAdminEmail);
        Role oldRole = user.getRole();
        user.setRole(newRole);
        User saved = userRepository.save(user);
        auditService.record(actingAdminEmail, AuditAction.ROLE_CHANGED, user.getEmail() + ": " + oldRole + " → " + newRole);
        return saved;
    }

    @Transactional
    public User setLocked(Long userId, boolean locked, String actingAdminEmail) {
        User user = findById(userId);
        ensureNotSelf(user, actingAdminEmail);
        user.setLocked(locked);
        User saved = userRepository.save(user);
        auditService.record(actingAdminEmail, locked ? AuditAction.USER_LOCKED : AuditAction.USER_UNLOCKED, user.getEmail());
        return saved;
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
