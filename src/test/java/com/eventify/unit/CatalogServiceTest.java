package com.eventify.unit;

import com.eventify.audit.AuditService;
import com.eventify.event.ArtistForm;
import com.eventify.event.ArtistRepository;
import com.eventify.event.CatalogService;
import com.eventify.event.Category;
import com.eventify.event.CategoryInUseException;
import com.eventify.event.CategoryRepository;
import com.eventify.event.DuplicateNameException;
import com.eventify.event.EventRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CatalogService birim testleri")
class CatalogServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private CatalogService catalogService;

    @Test
    @DisplayName("İçinde etkinlik olan kategori silinemez")
    @Tag("F-09")
    void deleteCategory_withEvents_isRejected() {
        Category konser = new Category("Konser", "kategori-konser.jpg");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(konser));
        when(eventRepository.existsByCategoryId(1L)).thenReturn(true);

        assertThrows(CategoryInUseException.class, () -> catalogService.deleteCategory(1L, "admin@eventify.local"));
        verify(categoryRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Aynı isimde ikinci sanatçı eklenemez")
    @Tag("F-09")
    void createArtist_withExistingName_isRejected() {
        ArtistForm form = new ArtistForm();
        form.setName(" Deniz Aksoy ");
        when(artistRepository.existsByNameIgnoreCase("Deniz Aksoy")).thenReturn(true);

        assertThrows(DuplicateNameException.class, () -> catalogService.createArtist(form));
        verify(artistRepository, never()).save(any());
    }
}
