package com.eventify.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ContactRequest {

    @NotBlank(message = "Ad soyad boş bırakılamaz")
    @Size(max = 100, message = "Ad soyad en fazla 100 karakter olabilir")
    private String name;

    @NotBlank(message = "E-posta boş bırakılamaz")
    @Email(message = "Geçerli bir e-posta adresi girin")
    @Size(max = 150, message = "E-posta en fazla 150 karakter olabilir")
    private String email;

    @NotBlank(message = "Konu boş bırakılamaz")
    @Size(max = 120, message = "Konu en fazla 120 karakter olabilir")
    private String subject;

    @NotBlank(message = "Mesaj boş bırakılamaz")
    @Size(min = 10, max = 2000, message = "Mesaj 10 ile 2000 karakter arasında olmalıdır")
    private String message;

    public ContactRequest() {
    }

    public ContactRequest(String name, String email, String subject, String message) {
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.message = message;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
