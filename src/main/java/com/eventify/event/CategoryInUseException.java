package com.eventify.event;

public class CategoryInUseException extends RuntimeException {

    public CategoryInUseException(String categoryName) {
        super(categoryName + " kategorisinde etkinlik olduğu için silinemez.");
    }
}
