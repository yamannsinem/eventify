package com.eventify.unit;

import com.eventify.user.CustomUserDetailsService;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomUserDetailsService birim testleri")
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    @DisplayName("Kullanıcının rolü ROLE_ önekli yetkiye dönüşür")
    @Tag("G-02")
    void loadUser_mapsRoleToAuthority() {
        User user = new User("Admin", "admin@mail.com", "HASH", Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("admin@mail.com")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("admin@mail.com");

        assertEquals("admin@mail.com", details.getUsername());
        assertEquals("ROLE_ADMIN", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    @DisplayName("BR-09: Kilitli hesap kilitli olarak işaretlenir")
    @Tag("F-02")
    void loadUser_lockedAccount_isLocked() {
        User user = new User("Ali", "ali@mail.com", "HASH", Role.USER);
        user.setLocked(true);
        when(userRepository.findByEmailIgnoreCase("ali@mail.com")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("ali@mail.com");

        assertFalse(details.isAccountNonLocked());
    }

    @Test
    @DisplayName("Kayıtlı olmayan e-postada hata fırlatılır")
    @Tag("F-02")
    void loadUser_unknownEmail_throws() {
        when(userRepository.findByEmailIgnoreCase("yok@mail.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername("yok@mail.com"));
    }
}
