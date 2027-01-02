package com.eventify.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(UserService.normalizeEmail(email))
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    @Transactional
    public boolean updateProfile(String currentEmail, ProfileUpdateRequest request) {
        User user = getByEmail(currentEmail);
        String newEmail = UserService.normalizeEmail(request.getEmail());
        boolean emailChanged = !user.getEmail().equals(newEmail);

        if (emailChanged && userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new EmailAlreadyUsedException(newEmail);
        }

        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone() == null || request.getPhone().isBlank() ? null : request.getPhone().trim());
        if (emailChanged) {
            user.setEmail(newEmail);
        }
        userRepository.save(user);
        return emailChanged;
    }

    @Transactional
    public void changePassword(String email, PasswordChangeRequest request) {
        User user = getByEmail(email);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidCurrentPasswordException();
        }
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new PasswordMismatchException();
        }
        if (request.getNewPassword().equals(request.getCurrentPassword())) {
            throw new SamePasswordException();
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
