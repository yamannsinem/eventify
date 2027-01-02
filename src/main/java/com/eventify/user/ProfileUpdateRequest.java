package com.eventify.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProfileUpdateRequest {

    @NotBlank(message = "Ad soyad boş bırakılamaz")
    @Size(max = 100, message = "Ad soyad en fazla 100 karakter olabilir")
    private String fullName;

    @NotBlank(message = "E-posta boş bırakılamaz")
    @Email(message = "Geçerli bir e-posta adresi girin")
    @Size(max = 150, message = "E-posta en fazla 150 karakter olabilir")
    private String email;

    @Pattern(regexp = "^$|^(\\+90|0)?\\s?5\\d{2}\\s?\\d{3}\\s?\\d{2}\\s?\\d{2}$",
            message = "Telefonu 05xx xxx xx xx biçiminde yaz")
    private String phone;

    public ProfileUpdateRequest() {
    }

    public ProfileUpdateRequest(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }

    public static ProfileUpdateRequest from(User user) {
        ProfileUpdateRequest request = new ProfileUpdateRequest(user.getFullName(), user.getEmail());
        request.setPhone(user.getPhone());
        return request;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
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
}
