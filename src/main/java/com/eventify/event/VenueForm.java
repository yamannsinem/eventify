package com.eventify.event;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class VenueForm {

    @NotBlank(message = "Mekan adı boş bırakılamaz")
    @Size(max = 100, message = "Mekan adı en fazla 100 karakter olabilir")
    private String name;

    @NotBlank(message = "Şehir boş bırakılamaz")
    @Size(max = 50, message = "Şehir en fazla 50 karakter olabilir")
    private String city;

    @NotNull(message = "Sıra sayısı girin")
    @Min(value = 1, message = "En az 1 sıra olmalıdır")
    @Max(value = 26, message = "En fazla 26 sıra olabilir (A-Z)")
    private Integer rowCount;

    @NotNull(message = "Sıradaki koltuk sayısını girin")
    @Min(value = 1, message = "Bir sırada en az 1 koltuk olmalıdır")
    @Max(value = 40, message = "Bir sırada en fazla 40 koltuk olabilir")
    private Integer seatsPerRow;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getRowCount() {
        return rowCount;
    }

    public void setRowCount(Integer rowCount) {
        this.rowCount = rowCount;
    }

    public Integer getSeatsPerRow() {
        return seatsPerRow;
    }

    public void setSeatsPerRow(Integer seatsPerRow) {
        this.seatsPerRow = seatsPerRow;
    }
}
