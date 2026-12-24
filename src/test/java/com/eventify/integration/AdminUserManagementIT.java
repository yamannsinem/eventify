package com.eventify.integration;

import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Admin kullanıcı yönetimi entegrasyon testleri (F-05)")
class AdminUserManagementIT {

    private static final String ADMIN_EMAIL = "admin@eventify.local";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private User admin;
    private User ali;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        admin = userRepository.save(new User("Admin", ADMIN_EMAIL, "HASH", Role.ADMIN));
        ali = userRepository.save(new User("Ali Veli", "ali@mail.com", "HASH", Role.USER));
    }

    @Test
    @DisplayName("Admin bir kullanıcının rolünü değiştirir")
    @Tag("F-05")
    void admin_changesRole() throws Exception {
        mockMvc.perform(post("/admin/users/" + ali.getId() + "/role")
                        .with(user(ADMIN_EMAIL).roles("ADMIN")).with(csrf())
                        .param("role", "ORGANIZER"))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("success"));

        assertEquals(Role.ORGANIZER, userRepository.findById(ali.getId()).orElseThrow().getRole());
    }

    @Test
    @DisplayName("Admin bir kullanıcıyı kilitler")
    @Tag("F-05")
    void admin_locksUser() throws Exception {
        mockMvc.perform(post("/admin/users/" + ali.getId() + "/lock")
                        .with(user(ADMIN_EMAIL).roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/users"));

        assertTrue(userRepository.findById(ali.getId()).orElseThrow().isLocked());
    }

    @Test
    @DisplayName("BR-11: Admin kendi hesabını kilitleyemez")
    @Tag("F-05")
    void admin_cannotLockSelf() throws Exception {
        mockMvc.perform(post("/admin/users/" + admin.getId() + "/lock")
                        .with(user(ADMIN_EMAIL).roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("error"));

        assertFalse(userRepository.findById(admin.getId()).orElseThrow().isLocked());
    }
}
