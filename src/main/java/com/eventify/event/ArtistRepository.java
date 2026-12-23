package com.eventify.event;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArtistRepository extends JpaRepository<Artist, Long> {

    List<Artist> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    Optional<Artist> findFirstByNameIgnoreCase(String name);
}
