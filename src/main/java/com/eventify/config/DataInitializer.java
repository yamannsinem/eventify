package com.eventify.config;

import com.eventify.user.Role;
import com.eventify.user.UserRepository;
import com.eventify.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@Order(1)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final UserService userService;

    @Value("${DEMO_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Value("${DEMO_ORGANIZER_PASSWORD:}")
    private String organizerPassword;

    @Value("${DEMO_USER_PASSWORD:}")
    private String userPassword;

    public DataInitializer(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        createIfMissing("Demo Admin", "admin@eventify.local", adminPassword, Role.ADMIN);
        createIfMissing("Demo Organizatör", "organizer@eventify.local", organizerPassword, Role.ORGANIZER);
        createIfMissing("Demo Kullanıcı", "user@eventify.local", userPassword, Role.USER);
    }

    private void createIfMissing(String fullName, String email, String password, Role role) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        if (password == null || password.isBlank()) {
            log.warn("{} için şifre tanımlı değil (.env), demo kullanıcısı oluşturulmadı", email);
            return;
        }
        userService.createUser(fullName, email, password, role);
        log.info("Demo kullanıcısı oluşturuldu: {} ({})", email, role);
    }
}
