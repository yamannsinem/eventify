package com.eventify.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoryForm {

    @NotBlank(message = "Kategori adı boş bırakılamaz")
    @Size(max = 50, message = "Kategori adı en fazla 50 karakter olabilir")
    private String name;

    @NotBlank(message = "Bir görsel seçin")
    private String imageName;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }
}
