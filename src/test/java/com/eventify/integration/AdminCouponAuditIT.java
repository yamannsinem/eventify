package com.eventify.integration;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditLogRepository;
import com.eventify.order.Coupon;
import com.eventify.order.CouponRepository;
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

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
@DisplayName("Admin kupon yönetimi ve işlem kaydı entegrasyon testleri")
class AdminCouponAuditIT {

    private static final String ADMIN = "admin@eventify.local";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private UserRepository userRepository;

    private User customer;

    @BeforeEach
    void setUp() {
        cleanUp();
        userRepository.save(new User("Admin", ADMIN, "hash", Role.ADMIN));
        customer = userRepository.save(new User("Ali", "ali@eventify.local", "hash", Role.USER));
    }

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
        couponRepository.deleteAll();
    }

    @Test
    @DisplayName("Admin kupon oluşturur, kod büyük harfle kaydedilir ve işlem kaydında görünür")
    @Tag("F-21")
    @Tag("F-25")
    void admin_createsCoupon() throws Exception {
        mockMvc.perform(post("/admin/coupons").with(csrf()).with(user(ADMIN).roles("ADMIN"))
                        .param("code", "yilbasi30")
                        .param("discountPercent", "30")
                        .param("maxUses", "100")
                        .param("validUntil", LocalDate.now().plusDays(7).toString()))
                .andExpect(redirectedUrl("/admin/coupons"));

        assertTrue(couponRepository.existsByCode("YILBASI30"));
        mockMvc.perform(get("/admin/coupons").with(user(ADMIN).roles("ADMIN")))
                .andExpect(content().string(containsString("YILBASI30")))
                .andExpect(content().string(containsString("Geçerli")));
        mockMvc.perform(get("/admin/logs").with(user(ADMIN).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kupon oluşturuldu")))
                .andExpect(content().string(containsString("YILBASI30 · %30 · 100 kullanım")));
    }

    @Test
    @DisplayName("Aynı kod veya sınır dışı indirim oranıyla kupon oluşturulamaz, form hatayla tekrar gösterilir")
    @Tag("F-21")
    void invalidCoupon_showsFormErrors() throws Exception {
        couponRepository.save(new Coupon("KIS25", 25, 10, LocalDate.now().plusDays(5), LocalDate.now().atStartOfDay()));

        mockMvc.perform(post("/admin/coupons").with(csrf()).with(user(ADMIN).roles("ADMIN"))
                        .param("code", "kis25")
                        .param("discountPercent", "10")
                        .param("maxUses", "5")
                        .param("validUntil", LocalDate.now().plusDays(3).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bu kupon kodu zaten var")));

        mockMvc.perform(post("/admin/coupons").with(csrf()).with(user(ADMIN).roles("ADMIN"))
                        .param("code", "YUKSEK")
                        .param("discountPercent", "95")
                        .param("maxUses", "5")
                        .param("validUntil", LocalDate.now().minusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("İndirim oranı %1 ile %90 arasında olmalı")));

        assertEquals(1, couponRepository.count());
    }

    @Test
    @DisplayName("Admin kuponu kapatıp yeniden açabilir, iki işlem de kayda geçer")
    @Tag("F-21")
    @Tag("F-25")
    void admin_deactivatesAndActivatesCoupon() throws Exception {
        Coupon coupon = couponRepository.save(new Coupon("KIS25", 25, 10, LocalDate.now().plusDays(5), LocalDate.now().atStartOfDay()));

        mockMvc.perform(post("/admin/coupons/" + coupon.getId() + "/deactivate").with(csrf()).with(user(ADMIN).roles("ADMIN")))
                .andExpect(redirectedUrl("/admin/coupons"));
        assertFalse(couponRepository.findByCode("KIS25").orElseThrow().isActive());

        mockMvc.perform(post("/admin/coupons/" + coupon.getId() + "/activate").with(csrf()).with(user(ADMIN).roles("ADMIN")))
                .andExpect(redirectedUrl("/admin/coupons"));
        assertTrue(couponRepository.findByCode("KIS25").orElseThrow().isActive());

        assertEquals(2, auditLogRepository.findAll().stream()
                .filter(log -> log.getAction() == AuditAction.COUPON_DEACTIVATED || log.getAction() == AuditAction.COUPON_ACTIVATED)
                .count());
    }

    @Test
    @DisplayName("Kullanıcı kilitleme kayda geçer, işlem türüne göre süzülebilir, tanımsız tür 400 döner")
    @Tag("F-25")
    void auditLog_filtersByAction() throws Exception {
        mockMvc.perform(post("/admin/users/" + customer.getId() + "/lock").with(csrf()).with(user(ADMIN).roles("ADMIN")))
                .andExpect(redirectedUrl("/admin/users"));
        mockMvc.perform(post("/admin/coupons").with(csrf()).with(user(ADMIN).roles("ADMIN"))
                        .param("code", "SUZGEC10")
                        .param("discountPercent", "10")
                        .param("maxUses", "10")
                        .param("validUntil", LocalDate.now().toString()))
                .andExpect(redirectedUrl("/admin/coupons"));

        mockMvc.perform(get("/admin/logs").param("action", "USER_LOCKED").with(user(ADMIN).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ali@eventify.local")))
                .andExpect(content().string(not(containsString("SUZGEC10"))));

        mockMvc.perform(get("/admin/logs").param("action", "YOK").with(user(ADMIN).roles("ADMIN")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Kupon ve işlem kaydı sayfalarını admin dışındaki roller açamaz")
    @Tag("F-21")
    @Tag("F-25")
    @Tag("G-02")
    void nonAdmins_areForbidden() throws Exception {
        mockMvc.perform(get("/admin/coupons").with(user("org@eventify.local").roles("ORGANIZER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/coupons").with(csrf()).with(user("ali@eventify.local").roles("USER"))
                        .param("code", "HACK10"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/logs").with(user("ali@eventify.local").roles("USER")))
                .andExpect(status().isForbidden());
    }
}
