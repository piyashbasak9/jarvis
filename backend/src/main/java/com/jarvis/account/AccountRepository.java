package com.jarvis.account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account,UUID> {
    List<Account> findAllByUserIdAndDeletedAtIsNullOrderBySortOrderAscNameAsc(UUID userId);
    Optional<Account> findByIdAndUserIdAndDeletedAtIsNull(UUID id,UUID userId);
}
