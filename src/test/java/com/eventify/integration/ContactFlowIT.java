package com.eventify.integration;

import com.eventify.contact.ContactMessage;
import com.eventify.contact.ContactMessageRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("İletişim formu entegrasyon testleri")
class ContactFlowIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    @BeforeEach
    void setUp() {
        contactMessageRepository.deleteAll();
    }

    @Test
    @DisplayName("Giriş yapmamış ziyaretçi mesaj gönderebilir, mesaj veritabanına kaydedilir")
    @Tag("D-01")
    void visitor_sendsMessage() throws Exception {
        mockMvc.perform(post("/iletisim").with(csrf())
                        .param("name", "Ayşe Yılmaz")
                        .param("email", "ayse@mail.com")
                        .param("subject", "Bilet iadesi")
                        .param("message", "Biletimi iade etmek istiyorum."))
                .andExpect(redirectedUrl("/iletisim"));

        assertEquals(1, contactMessageRepository.count());
    }

    @Test
    @DisplayName("Boş mesaj gönderilemez, formda hata gösterilir")
    @Tag("D-01")
    void emptyMessage_showsError() throws Exception {
        mockMvc.perform(post("/iletisim").with(csrf())
                        .param("name", "Ayşe Yılmaz")
                        .param("email", "ayse@mail.com")
                        .param("subject", "Bilet iadesi")
                        .param("message", ""))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "message"));

        assertEquals(0, contactMessageRepository.count());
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
}
