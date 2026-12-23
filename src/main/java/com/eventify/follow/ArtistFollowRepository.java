package com.eventify.follow;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArtistFollowRepository extends JpaRepository<ArtistFollow, Long> {

    Optional<ArtistFollow> findByFollowerEmailIgnoreCaseAndArtistId(String email, Long artistId);

    List<ArtistFollow> findByFollowerEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    List<ArtistFollow> findByArtistId(Long artistId);

    long countByArtistId(Long artistId);
}
