package com.eventify.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ArtistForm {

    @NotBlank(message = "Sanatçı adı boş bırakılamaz")
    @Size(max = 100, message = "Sanatçı adı en fazla 100 karakter olabilir")
    private String name;

    @Size(max = 500, message = "Tanıtım yazısı en fazla 500 karakter olabilir")
    private String bio;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
