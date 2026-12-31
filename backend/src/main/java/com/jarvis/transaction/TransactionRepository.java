package com.jarvis.transaction;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<FinanceTransaction, UUID> {
    Page<FinanceTransaction> findAllByUserIdAndDeletedAtIsNullAndOccurredAtBetween(
            UUID userId,
            Instant from,
            Instant to,
            Pageable pageable);
    Optional<FinanceTransaction> findByIdAndUserIdAndDeletedAtIsNull(UUID id, UUID userId);
    List<FinanceTransaction> findAllByUserIdAndDeletedAtIsNull(UUID userId);
}
