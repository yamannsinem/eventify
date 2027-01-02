package com.eventify.user;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationRequest {

    @NotBlank(message = "Ad soyad boş bırakılamaz")
    @Size(max = 100, message = "Ad soyad en fazla 100 karakter olabilir")
    private String fullName;

    @NotBlank(message = "E-posta boş bırakılamaz")
    @Email(message = "Geçerli bir e-posta adresi girin")
    @Size(max = 150, message = "E-posta en fazla 150 karakter olabilir")
    private String email;

    @NotBlank(message = "Şifre boş bırakılamaz")
    @Size(min = 8, max = 64, message = "Şifre 8 ile 64 karakter arasında olmalıdır")
    private String password;

    @NotBlank(message = "Şifre tekrarı boş bırakılamaz")
    private String confirmPassword;

    @AssertTrue(message = "Kayıt olmak için KVKK aydınlatma metnini okuduğunu onaylamalısın")
    private boolean kvkkAccepted;

    public RegistrationRequest() {
    }

    public RegistrationRequest(String fullName, String email, String password, String confirmPassword) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public boolean isKvkkAccepted() {
        return kvkkAccepted;
    }

    public void setKvkkAccepted(boolean kvkkAccepted) {
        this.kvkkAccepted = kvkkAccepted;
    }
}
