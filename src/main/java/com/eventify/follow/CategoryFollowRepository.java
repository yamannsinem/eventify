package com.eventify.follow;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryFollowRepository extends JpaRepository<CategoryFollow, Long> {

    Optional<CategoryFollow> findByFollowerEmailIgnoreCaseAndCategoryId(String email, Long categoryId);

    List<CategoryFollow> findByFollowerEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    List<CategoryFollow> findByCategoryId(Long categoryId);
}
