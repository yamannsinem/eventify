package com.eventify.unit;

import com.eventify.contact.ContactMessage;
import com.eventify.contact.ContactMessageRepository;
import com.eventify.contact.ContactRequest;
import com.eventify.contact.ContactService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContactService birim testleri")
class ContactServiceTest {

    @Mock
    private ContactMessageRepository contactMessageRepository;

    @InjectMocks
    private ContactService contactService;

    @Test
    @DisplayName("Mesaj boşlukları temizlenip okunmamış olarak kaydedilir")
    @Tag("D-01")
    void send_savesTrimmedUnreadMessage() {
        when(contactMessageRepository.save(any(ContactMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ContactMessage saved = contactService.send(
                new ContactRequest("  Ayşe Yılmaz ", " AYSE@MAIL.COM ", " Bilet iadesi ", " Biletimi iade etmek istiyorum. "));

        assertEquals("Ayşe Yılmaz", saved.getName());
        assertEquals("ayse@mail.com", saved.getEmail());
        assertEquals("Bilet iadesi", saved.getSubject());
        assertFalse(saved.isRead());
    }

    @Test
    @DisplayName("Admin mesajı okundu olarak işaretleyebilir")
    @Tag("D-01")
    void markAsRead_setsReadTrue() {
        ContactMessage message = new ContactMessage("Ayşe", "ayse@mail.com", "Konu", "Mesaj içeriği burada.");
        when(contactMessageRepository.findById(7L)).thenReturn(Optional.of(message));

        contactService.markAsRead(7L);

        assertTrue(message.isRead());
    }
}
