package com.eventify.integration;

import com.eventify.user.ApplicationStatus;
import com.eventify.user.OrganizerApplication;
import com.eventify.user.OrganizerApplicationRepository;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Organizatör başvurusu entegrasyon testleri")
class OrganizerApplicationIT {

    private static final String CUSTOMER = "deniz@eventify.local";
    private static final String ADMIN = "admin@eventify.local";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrganizerApplicationRepository applicationRepository;

    @BeforeEach
    void setUp() {
        cleanUp();
        userRepository.save(new User("Deniz Kaya", CUSTOMER, "hash", Role.USER));
        userRepository.save(new User("Demo Admin", ADMIN, "hash", Role.ADMIN));
    }

    @AfterEach
    void cleanUp() {
        applicationRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Müşteri başvurur, ikinci başvurusu engellenir, admin onaylayınca organizatör olur")
    @Tag("F-21")
    void customer_applies_adminApproves_customerBecomesOrganizer() throws Exception {
        mockMvc.perform(applyAs(CUSTOMER))
                .andExpect(redirectedUrl("/me/organizer-application"));

        mockMvc.perform(applyAs(CUSTOMER))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Değerlendirmede olan bir başvurun zaten var.")));

        mockMvc.perform(get("/me/organizer-application").with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(containsString("Değerlendiriliyor")));

        List<OrganizerApplication> applications = applicationRepository.findAll();
        assertEquals(1, applications.size());
        Long id = applications.get(0).getId();

        mockMvc.perform(get("/admin/applications").with(user(ADMIN).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kıyı Organizasyon")));

        mockMvc.perform(post("/admin/applications/" + id + "/approve").with(csrf()).with(user(ADMIN).roles("ADMIN")))
                .andExpect(redirectedUrl("/admin/applications"));

        assertEquals(Role.ORGANIZER, userRepository.findByEmailIgnoreCase(CUSTOMER).orElseThrow().getRole());
        assertEquals(ApplicationStatus.APPROVED, applicationRepository.findById(id).orElseThrow().getStatus());
    }

    @Test
    @DisplayName("Başvuru sayfası yalnızca müşteriye, karar yalnızca admine açıktır, gerekçesiz ret yapılmaz")
    @Tag("F-21")
    @Tag("G-02")
    void onlyCustomersApply_onlyAdminsDecide_rejectNeedsReason() throws Exception {
        mockMvc.perform(get("/me/organizer-application").with(user("org@eventify.local").roles("ORGANIZER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(applyAs(CUSTOMER));
        Long id = applicationRepository.findAll().get(0).getId();

        mockMvc.perform(post("/admin/applications/" + id + "/approve").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/applications/" + id + "/reject").with(csrf()).with(user(ADMIN).roles("ADMIN")))
                .andExpect(flash().attribute("error", "Ret gerekçesi en az 10 karakter olmalı."));
        assertEquals(ApplicationStatus.PENDING, applicationRepository.findById(id).orElseThrow().getStatus());

        mockMvc.perform(post("/admin/applications/" + id + "/reject").with(csrf()).with(user(ADMIN).roles("ADMIN"))
                        .param("note", "Etkinlik deneyimini anlatan bir web sitesi ekle."))
                .andExpect(redirectedUrl("/admin/applications"));

        mockMvc.perform(get("/me/organizer-application").with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(containsString("Etkinlik deneyimini anlatan bir web sitesi ekle.")))
                .andExpect(content().string(containsString("application-submit")));
        assertEquals(Role.USER, userRepository.findByEmailIgnoreCase(CUSTOMER).orElseThrow().getRole());
    }


    @Test
    @DisplayName("Eksik başvuru formu hatalarıyla geri döner, sonuçlanmış başvuru ikinci kez onaylanamaz")
    @Tag("F-21")
    void invalidForm_andDecidedApplicationCannotBeApprovedAgain() throws Exception {
        mockMvc.perform(post("/me/organizer-application").with(csrf()).with(user(CUSTOMER).roles("USER"))
                        .param("organizationName", "").param("phone", "0212 123 45 67")
                        .param("city", "İzmir").param("website", "ftp://kiyi")
                        .param("description", "Kısa"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Organizasyon ya da şirket adını yaz")))
                .andExpect(content().string(containsString("Telefonu 05xx xxx xx xx biçiminde yaz")))
                .andExpect(content().string(containsString("Web adresi http:// ya da https:// ile başlamalı")))
                .andExpect(content().string(containsString("Açıklama 30 ile 1000 karakter arasında olmalı")));
        assertEquals(0, applicationRepository.count());

        mockMvc.perform(applyAs(CUSTOMER));
        Long id = applicationRepository.findAll().get(0).getId();
        mockMvc.perform(post("/admin/applications/" + id + "/approve").with(csrf()).with(user(ADMIN).roles("ADMIN")));
        mockMvc.perform(post("/admin/applications/" + id + "/approve").with(csrf()).with(user(ADMIN).roles("ADMIN")))
                .andExpect(redirectedUrl("/admin/applications"))
                .andExpect(flash().attribute("error", "Bu başvuru zaten sonuçlandırılmış."));
        mockMvc.perform(post("/admin/applications/999999/approve").with(csrf()).with(user(ADMIN).roles("ADMIN")))
                .andExpect(flash().attribute("error", "Başvuru bulunamadı."));
    }
    private MockHttpServletRequestBuilder applyAs(String email) {
        return post("/me/organizer-application").with(csrf()).with(user(email).roles("USER"))
                .param("organizationName", "Kıyı Organizasyon")
                .param("phone", "0555 123 45 67")
                .param("city", "İzmir")
                .param("website", "https://kiyi.example.com")
                .param("description", "Ege kıyısında yaz boyunca açık hava konserleri düzenliyoruz.");
    }
}
