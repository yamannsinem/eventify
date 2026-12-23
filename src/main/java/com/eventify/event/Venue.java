package com.eventify.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "venues")
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String city;

    @Column(name = "row_count", nullable = false)
    private int rowCount;

    @Column(name = "seats_per_row", nullable = false)
    private int seatsPerRow;

    protected Venue() {
    }

    public Venue(String name, String city, int rowCount, int seatsPerRow) {
        this.name = name;
        this.city = city;
        this.rowCount = rowCount;
        this.seatsPerRow = seatsPerRow;
    }

    public int getCapacity() {
        return rowCount * seatsPerRow;
    }

    public List<String> getRowLabels() {
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < rowCount; i++) {
            labels.add(String.valueOf((char) ('A' + i)));
        }
        return labels;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public int getRowCount() {
        return rowCount;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }
}
