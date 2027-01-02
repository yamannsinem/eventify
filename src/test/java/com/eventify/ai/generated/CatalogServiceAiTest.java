package com.eventify.ai.generated;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.CatalogService;
import com.eventify.event.Category;
import com.eventify.event.CategoryInUseException;
import com.eventify.event.CategoryRepository;
import com.eventify.event.EventRepository;
import com.eventify.event.NotFoundException;
import com.eventify.event.VenueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@Tag("AI")
@DisplayName("AI kapsam testi: CatalogService")
class CatalogServiceAiTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private VenueRepository venueRepository;

    @Mock
    private EventRepository eventRepository;

    private CatalogService catalogService;

    @BeforeEach
    void setUp() {
        catalogService = new CatalogService(categoryRepository, artistRepository, venueRepository, eventRepository);
    }

    @Test
    @DisplayName("Şehirler başarıyla listelenir")
    @Tag("F-06")
    void findCities_citiesExist_returnsCityList() {
        List<String> cities = List.of("İstanbul", "Ankara", "İzmir");
        when(venueRepository.findCities()).thenReturn(cities);

        List<String> result = catalogService.findCities();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("İstanbul", result.get(0));
        verify(venueRepository).findCities();
    }

    @Test
    @DisplayName("Mevcut sanatçı getirilir")
    @Tag("F-07")
    void findArtist_existingArtist_returnsArtist() {
        Long artistId = 1L;
        Artist artist = new Artist("Tarkan", "Pop müzik sanatçısı");
        when(artistRepository.findById(artistId)).thenReturn(Optional.of(artist));

        Artist result = catalogService.findArtist(artistId);

        assertNotNull(result);
        assertEquals("Tarkan", result.getName());
        verify(artistRepository).findById(artistId);
    }

    @Test
    @DisplayName("Sanatçı bulunamadığında NotFoundException fırlatılır")
    @Tag("F-07")
    void findArtist_notFound_throwsNotFoundException() {
        Long artistId = 99L;
        when(artistRepository.findById(artistId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> catalogService.findArtist(artistId));
        assertEquals("Sanatçı bulunamadı", exception.getMessage());
        verify(artistRepository).findById(artistId);
    }

    @Test
    @DisplayName("Silinecek kategori bulunamadığında NotFoundException fırlatılır")
    @Tag("F-09")
    void deleteCategory_notFound_throwsNotFoundException() {
        Long categoryId = 99L;
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> catalogService.deleteCategory(categoryId));
        assertEquals("Kategori bulunamadı", exception.getMessage());
        verify(categoryRepository).findById(categoryId);
    }

    @Test
    @DisplayName("Kategori kullanımda olduğunda CategoryInUseException fırlatılır")
    @Tag("F-09")
    void deleteCategory_inUse_throwsCategoryInUseException() {
        Long categoryId = 1L;
        Category category = new Category("Konser", "konser.jpg");
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(eventRepository.existsByCategoryId(categoryId)).thenReturn(true);

        assertThrows(CategoryInUseException.class, () -> catalogService.deleteCategory(categoryId));
        verify(categoryRepository).findById(categoryId);
        verify(eventRepository).existsByCategoryId(categoryId);
    }

    @Test
    @DisplayName("Kullanımda olmayan kategori başarıyla silinir")
    @Tag("F-09")
    void deleteCategory_notInUse_deletesCategory() {
        Long categoryId = 1L;
        Category category = new Category("Tiyatro", "tiyatro.jpg");
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(eventRepository.existsByCategoryId(categoryId)).thenReturn(false);

        catalogService.deleteCategory(categoryId);

        verify(categoryRepository).findById(categoryId);
        verify(eventRepository).existsByCategoryId(categoryId);
        verify(categoryRepository).delete(category);
    }
}
