package com.eventify.unit;

import com.eventify.event.Artist;
import com.eventify.event.ArtistForm;
import com.eventify.event.ArtistRepository;
import com.eventify.event.CatalogService;
import com.eventify.event.Category;
import com.eventify.event.CategoryForm;
import com.eventify.event.CategoryInUseException;
import com.eventify.event.CategoryRepository;
import com.eventify.event.DuplicateNameException;
import com.eventify.event.EventRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

    @InjectMocks
    private CatalogService catalogService;

    @Test
    @DisplayName("İçinde etkinlik olan kategori silinemez")
    @Tag("F-09")
    void deleteCategory_withEvents_isRejected() {
        Category konser = new Category("Konser", "kategori-konser.jpg");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(konser));
        when(eventRepository.existsByCategoryId(1L)).thenReturn(true);

        assertThrows(CategoryInUseException.class, () -> catalogService.deleteCategory(1L));
        verify(categoryRepository, never()).delete(any());
    }

    @ParameterizedTest(name = "\"{0}\" adı mevcut \"Deniz Aksoy\" ile aynı sayılır")
    @ValueSource(strings = {"Deniz Aksoy", " deniz aksoy ", "DENİZ AKSOY", "DENIZ AKSOY"})
    @DisplayName("Aynı isimde ikinci sanatçı eklenemez; büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır")
    @Tag("F-09")
    void createArtist_withExistingName_isRejected(String name) {
        ArtistForm form = new ArtistForm();
        form.setName(name);
        when(artistRepository.findAll()).thenReturn(List.of(new Artist("Deniz Aksoy", null)));

        assertThrows(DuplicateNameException.class, () -> catalogService.createArtist(form));
        verify(artistRepository, never()).save(any());
    }

    @Test
    @DisplayName("Aynı isimde ikinci kategori eklenemez, listede olmayan görsel yerine varsayılan görsel kullanılır")
    @Tag("F-09")
    void createCategory_uniqueName_andUnknownImageFallsBack() {
        CategoryForm duplicate = categoryForm(" konser ", "kategori-konser.jpg");
        when(categoryRepository.findAll()).thenReturn(List.of(new Category("Konser", "kategori-konser.jpg")));
        assertThrows(DuplicateNameException.class, () -> catalogService.createCategory(duplicate));

        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Category dans = catalogService.createCategory(categoryForm("Dans", "../../etc/passwd"));
        Category opera = catalogService.createCategory(categoryForm("Opera", CatalogService.IMAGES.get(0)));

        assertEquals("panel-isiklar.jpg", dans.getImageName());
        assertEquals(CatalogService.IMAGES.get(0), opera.getImageName());
    }

    @Test
    @DisplayName("Etkinliği olmayan kategori silinir, boş isimle kategori aranmaz")
    @Tag("F-09")
    void deleteCategory_withoutEvents_andBlankNameLookup() {
        Category dans = new Category("Dans", "kategori-dans.jpg");
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(dans));
        when(eventRepository.existsByCategoryId(2L)).thenReturn(false);

        catalogService.deleteCategory(2L);

        verify(categoryRepository).delete(dans);
        assertTrue(catalogService.findCategoryByName(" ").isEmpty());
        assertTrue(catalogService.findCategoryByName(null).isEmpty());
    }

    @Test
    @DisplayName("Sanatçı adı ve tanıtım yazısı kırpılarak kaydedilir, boş tanıtım yazısı saklanmaz")
    @Tag("F-09")
    void createArtist_trimsNameAndDropsBlankBio() {
        when(artistRepository.save(any(Artist.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArtistForm withBio = new ArtistForm();
        withBio.setName("  Deniz Aksoy ");
        withBio.setBio("  Ankara doğumlu şarkıcı.  ");
        ArtistForm blankBio = new ArtistForm();
        blankBio.setName("Gri Kuşlar");
        blankBio.setBio("   ");

        Artist deniz = catalogService.createArtist(withBio);
        Artist gri = catalogService.createArtist(blankBio);

        assertEquals("Deniz Aksoy", deniz.getName());
        assertEquals("Ankara doğumlu şarkıcı.", deniz.getBio());
        assertNull(gri.getBio());
    }

    private static CategoryForm categoryForm(String name, String imageName) {
        CategoryForm form = new CategoryForm();
        form.setName(name);
        form.setImageName(imageName);
        return form;
    }
}
