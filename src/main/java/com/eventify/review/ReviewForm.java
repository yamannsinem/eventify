package com.eventify.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReviewForm {

    @NotNull(message = "Puan 1 ile 5 arasında olmalı.")
    @Min(value = 1, message = "Puan 1 ile 5 arasında olmalı.")
    @Max(value = 5, message = "Puan 1 ile 5 arasında olmalı.")
    private Integer rating;

    @Size(max = 500, message = "Yorum en fazla 500 karakter olabilir.")
    private String comment;

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
