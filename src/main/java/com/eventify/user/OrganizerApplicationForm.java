package com.eventify.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class OrganizerApplicationForm {

    @NotBlank(message = "Organizasyon ya da şirket adını yaz")
    @Size(max = 100, message = "Organizasyon adı en fazla 100 karakter olabilir")
    private String organizationName;

    @NotBlank(message = "Telefon numaranı yaz")
    @Pattern(regexp = "^(\\+90|0)?\\s?5\\d{2}\\s?\\d{3}\\s?\\d{2}\\s?\\d{2}$",
            message = "Telefonu 05xx xxx xx xx biçiminde yaz")
    private String phone;

    @NotBlank(message = "Listeden bir il seç")
    private String city;

    @Size(max = 200, message = "Web adresi en fazla 200 karakter olabilir")
    @Pattern(regexp = "^$|^https?://\\S+$", message = "Web adresi http:// ya da https:// ile başlamalı")
    private String website;

    @NotBlank(message = "Ne tür etkinlikler düzenlediğini anlat")
    @Size(min = 30, max = 1000, message = "Açıklama 30 ile 1000 karakter arasında olmalı")
    private String description;

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
