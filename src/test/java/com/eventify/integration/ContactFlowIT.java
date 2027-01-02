package com.eventify.integration;

import com.eventify.contact.ContactMessage;
import com.eventify.contact.ContactMessageRepository;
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

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("İletişim formu entegrasyon testleri")
class ContactFlowIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        contactMessageRepository.deleteAll();
    }

    @Test
    @DisplayName("Admin gelen mesajları görür ve okundu olarak işaretler")
    @Tag("D-01")
    void admin_readsMessage() throws Exception {
        ContactMessage saved = contactMessageRepository.save(
                new ContactMessage("Ayşe Yılmaz", "ayse@mail.com", "Bilet iadesi", "Biletimi iade etmek istiyorum."));

        mockMvc.perform(get("/admin/messages").with(user("admin@eventify.local").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bilet iadesi")));

        mockMvc.perform(post("/admin/messages/" + saved.getId() + "/read")
                        .with(user("admin@eventify.local").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/messages"));

        assertTrue(contactMessageRepository.findById(saved.getId()).orElseThrow().isRead());
    }

    @Test
    @DisplayName("Giriş yapan kullanıcının adı ve e-postası forma hazır gelir, 10 karakterden kısa mesaj gönderilmez")
    @Tag("D-01")
    void contactForm_prefilledForMember_andShortMessageRejected() throws Exception {
        userRepository.deleteAll();
        userRepository.save(new User("Ayşe Yılmaz", "ayse@mail.com", "hash", Role.USER));

        mockMvc.perform(get("/iletisim").with(user("ayse@mail.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"Ayşe Yılmaz\"")))
                .andExpect(content().string(containsString("value=\"ayse@mail.com\"")));

        mockMvc.perform(post("/iletisim").with(csrf())
                        .param("name", "Ayşe Yılmaz").param("email", "ayse@mail.com")
                        .param("subject", "Bilet").param("message", "Kısa yazı"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mesaj 10 ile 2000 karakter arasında olmalıdır")));
        assertEquals(0, contactMessageRepository.count());
        userRepository.deleteAll();
    }
}
