package com.eventify.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserAvatarRepository extends JpaRepository<UserAvatar, Long> {

    Optional<UserAvatar> findByUserId(Long userId);

    @Query("select a.updatedAt from UserAvatar a where lower(a.user.email) = lower(:email)")
    Optional<LocalDateTime> findUpdatedAtByUserEmail(@Param("email") String email);

    void deleteByUserId(Long userId);
}
