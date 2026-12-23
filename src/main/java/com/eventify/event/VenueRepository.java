package com.eventify.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface VenueRepository extends JpaRepository<Venue, Long> {

    List<Venue> findAllByOrderByCityAscNameAsc();

    @Query("select distinct v.city from Venue v order by v.city")
    List<String> findCities();

    Optional<Venue> findFirstByNameIgnoreCase(String name);
}
