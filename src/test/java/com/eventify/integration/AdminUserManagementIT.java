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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Admin kullanıcı yönetimi entegrasyon testleri (F-05)")
class AdminUserManagementIT {

    private static final String ADMIN_EMAIL = "admin@eventify.local";
    private static final String PASSWORD = "Sifre1234";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User admin;
    private User ali;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        admin = userRepository.save(new User("Admin", ADMIN_EMAIL, "HASH", Role.ADMIN));
        ali = userRepository.save(new User("Ali Veli", "ali@mail.com", "HASH", Role.USER));
    }

    @Test
    @DisplayName("Admin kendi hesabını kilitleyemez")
    @Tag("F-05")
    void admin_cannotLockSelf() throws Exception {
        mockMvc.perform(post("/admin/users/" + admin.getId() + "/lock")
                        .with(user(ADMIN_EMAIL).roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("error"));

        assertFalse(userRepository.findById(admin.getId()).orElseThrow().isLocked());
    }

    @Test
    @DisplayName("Kilitlenen ve rolü değiştirilen kullanıcının açık oturumu hemen kapanır")
    @Tag("G-07")
    void lockAndRoleChange_endActiveSessions() throws Exception {
        User musteri = userRepository.save(new User("Oturum Müşteri", "oturum@mail.com", passwordEncoder.encode(PASSWORD), Role.USER));
        User organizator = userRepository.save(new User("Oturum Organizatör", "org-oturum@mail.com", passwordEncoder.encode(PASSWORD), Role.ORGANIZER));
        MockHttpSession musteriOturumu = login("oturum@mail.com");
        MockHttpSession organizatorOturumu = login("org-oturum@mail.com");
        mockMvc.perform(get("/me").session(musteriOturumu)).andExpect(status().isOk());
        mockMvc.perform(get("/organizer").session(organizatorOturumu)).andExpect(status().isOk());

        mockMvc.perform(post("/admin/users/" + musteri.getId() + "/lock").with(user(ADMIN_EMAIL).roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/users"));
        mockMvc.perform(post("/admin/users/" + organizator.getId() + "/role").param("role", "USER")
                        .with(user(ADMIN_EMAIL).roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/users"));

        mockMvc.perform(get("/me").session(musteriOturumu)).andExpect(redirectedUrl("/login?expired"));
        mockMvc.perform(get("/organizer").session(organizatorOturumu)).andExpect(redirectedUrl("/login?expired"));
    }

    private MockHttpSession login(String email) throws Exception {
        return (MockHttpSession) mockMvc.perform(formLogin("/login").userParameter("email").user(email).password(PASSWORD))
                .andExpect(authenticated().withUsername(email))
                .andReturn().getRequest().getSession(false);
    }

    @Test
    @DisplayName("Admin kendi rolünü ve olmayan kullanıcıyı değiştiremez, kilitli hesabın kilidini açabilir")
    @Tag("F-05")
    void roleChangeErrors_andUnlock() throws Exception {
        mockMvc.perform(post("/admin/users/" + admin.getId() + "/role").param("role", "USER")
                        .with(user(ADMIN_EMAIL).roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("error"));
        assertEquals(Role.ADMIN, userRepository.findById(admin.getId()).orElseThrow().getRole());

        mockMvc.perform(post("/admin/users/999999/role").param("role", "ORGANIZER")
                        .with(user(ADMIN_EMAIL).roles("ADMIN")).with(csrf()))
                .andExpect(flash().attribute("error", containsString("999999")));

        ali.setLocked(true);
        userRepository.save(ali);
        mockMvc.perform(post("/admin/users/" + ali.getId() + "/unlock")
                        .with(user(ADMIN_EMAIL).roles("ADMIN")).with(csrf()))
                .andExpect(flash().attribute("success", "ali@mail.com hesabının kilidi açıldı."));
        assertFalse(userRepository.findById(ali.getId()).orElseThrow().isLocked());
    }
}
