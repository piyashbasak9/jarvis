package com.jarvis.category;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    boolean existsByUserId(UUID userId);
    boolean existsByIdAndUserId(UUID id, UUID userId);
    java.util.List<Category> findAllByUserIdOrderByTypeAscNameAsc(UUID userId);
}
