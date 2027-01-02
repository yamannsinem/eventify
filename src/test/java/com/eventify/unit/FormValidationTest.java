package com.eventify.unit;

import com.eventify.contact.ContactRequest;
import com.eventify.event.EventForm;
import com.eventify.event.VenueForm;
import com.eventify.user.OrganizerApplicationForm;
import com.eventify.user.ProfileUpdateRequest;
import com.eventify.user.RegistrationRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Form doğrulama sınır değer testleri")
class FormValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    @ParameterizedTest(name = "{0} alanı {1} karakter -> geçerli mi: {2}")
    @CsvSource({
            "password, 7, false",
            "password, 8, true",
            "password, 64, true",
            "password, 65, false",
            "fullName, 0, false",
            "fullName, 100, true",
            "fullName, 101, false"
    })
    @DisplayName("Kayıt formu: şifre 8-64 karakter, ad soyad boş olamaz ve en fazla 100 karakter")
    @Tag("F-01")
    void registration_lengthBoundaries(String field, int length, boolean valid) {
        RegistrationRequest form = new RegistrationRequest();
        if (field.equals("password")) {
            form.setPassword("a".repeat(length));
        } else {
            form.setFullName("a".repeat(length));
        }

        assertEquals(valid, validator.validateProperty(form, field).isEmpty());
    }

    @ParameterizedTest(name = "\"{0}\" e-posta olarak geçerli mi: {1}")
    @CsvSource({
            "ayse@mail.com, true",
            "ayse.yilmaz@eventify.com.tr, true",
            "ayse.mail.com, false",
            "ayse@, false",
            "'', false"
    })
    @DisplayName("Kayıt formu: e-posta boş olamaz ve geçerli biçimde olmalı")
    @Tag("F-01")
    void registration_emailFormat(String email, boolean valid) {
        RegistrationRequest form = new RegistrationRequest();
        form.setEmail(email);

        assertEquals(valid, validator.validateProperty(form, "email").isEmpty());
    }

    @ParameterizedTest(name = "{0} = {1} TL -> geçerli mi: {2}")
    @CsvSource({
            "price, -1, false",
            "price, 0, true",
            "price, 100000, true",
            "price, 100001, false",
            "frontPrice, -1, false",
            "frontPrice, 100000, true",
            "frontPrice, 100001, false",
            "middlePrice, -1, false",
            "middlePrice, 0, true",
            "middlePrice, 100001, false"
    })
    @DisplayName("Etkinlik formu: standart, 1. ve 2. kategori fiyatı 0 ile 100000 TL arasında olmalı")
    @Tag("F-08")
    @Tag("F-11")
    void eventForm_priceBoundaries(String field, int value, boolean valid) {
        EventForm form = new EventForm();
        switch (field) {
            case "price" -> form.setPrice(value);
            case "frontPrice" -> form.setFrontPrice(value);
            default -> form.setMiddlePrice(value);
        }

        assertEquals(valid, validator.validateProperty(form, field).isEmpty());
    }

    @ParameterizedTest(name = "Şu andan {0} dakika sonrası geçerli mi: {1}")
    @CsvSource({
            "-60, false",
            "-1, false",
            "5, true",
            "525600, true"
    })
    @DisplayName("Etkinlik formu: tarih ileri bir tarih olmalı, etkinlik adı boş olamaz")
    @Tag("F-08")
    void eventForm_startsAtMustBeInFuture(long minutes, boolean valid) {
        EventForm form = new EventForm();
        form.setStartsAt(LocalDateTime.now().plusMinutes(minutes));
        form.setTitle(" ");

        assertEquals(valid, validator.validateProperty(form, "startsAt").isEmpty());
        assertEquals(1, validator.validateProperty(form, "title").size());
    }

    @ParameterizedTest(name = "{0} = {1} -> geçerli mi: {2}")
    @CsvSource({
            "rowCount, 0, false",
            "rowCount, 1, true",
            "rowCount, 26, true",
            "rowCount, 27, false",
            "seatsPerRow, 0, false",
            "seatsPerRow, 1, true",
            "seatsPerRow, 40, true",
            "seatsPerRow, 41, false"
    })
    @DisplayName("Mekan formu: 1-26 sıra (A-Z) ve sırada 1-40 koltuk olabilir")
    @Tag("F-09")
    void venueForm_rowAndSeatBoundaries(String field, int value, boolean valid) {
        VenueForm form = new VenueForm();
        if (field.equals("rowCount")) {
            form.setRowCount(value);
        } else {
            form.setSeatsPerRow(value);
        }

        assertEquals(valid, validator.validateProperty(form, field).isEmpty());
    }

    @ParameterizedTest(name = "{0} karakterlik mesaj geçerli mi: {1}")
    @CsvSource({
            "9, false",
            "10, true",
            "2000, true",
            "2001, false"
    })
    @DisplayName("İletişim formu: mesaj 10 ile 2000 karakter arasında olmalı")
    @Tag("D-01")
    void contact_messageLengthBoundaries(int length, boolean valid) {
        ContactRequest form = new ContactRequest("Ayşe Yılmaz", "ayse@mail.com", "Bilet", "m".repeat(length));

        assertEquals(valid, validator.validateProperty(form, "message").isEmpty());
    }

    @ParameterizedTest(name = "\"{0}\" başvuruda geçerli mi: {1}, profilde geçerli mi: {2}")
    @CsvSource({
            "0555 123 45 67, true, true",
            "05551234567, true, true",
            "+90 555 123 45 67, true, true",
            "5551234567, true, true",
            "0212 123 45 67, false, false",
            "0555 123 45, false, false",
            "0555 123 45 678, false, false",
            "telefon, false, false",
            "'', false, true"
    })
    @DisplayName("Telefon 05xx xxx xx xx biçiminde olmalı; başvuruda zorunlu, profilde boş bırakılabilir")
    @Tag("F-21")
    @Tag("F-22")
    void phoneFormats_forApplicationAndProfile(String phone, boolean validForApplication, boolean validForProfile) {
        OrganizerApplicationForm application = new OrganizerApplicationForm();
        application.setPhone(phone);
        ProfileUpdateRequest profile = new ProfileUpdateRequest();
        profile.setPhone(phone);

        assertEquals(validForApplication, validator.validateProperty(application, "phone").isEmpty());
        assertEquals(validForProfile, validator.validateProperty(profile, "phone").isEmpty());
    }

    @ParameterizedTest(name = "{0} = \"{1}\" -> geçerli mi: {2}")
    @CsvSource({
            "description, 29, false",
            "description, 30, true",
            "description, 1000, true",
            "description, 1001, false",
            "website, https://kiyi.example.com, true",
            "website, http://kiyi.example.com, true",
            "website, '', true",
            "website, ftp://kiyi.example.com, false",
            "website, kiyi.example.com, false"
    })
    @DisplayName("Organizatör başvurusu: açıklama 30-1000 karakter, web adresi boş ya da http(s):// ile başlar")
    @Tag("F-21")
    void application_descriptionAndWebsite(String field, String value, boolean valid) {
        OrganizerApplicationForm form = new OrganizerApplicationForm();
        if (field.equals("description")) {
            form.setDescription("a".repeat(Integer.parseInt(value)));
        } else {
            form.setWebsite(value);
        }

        assertEquals(valid, validator.validateProperty(form, field).isEmpty());
    }
}
