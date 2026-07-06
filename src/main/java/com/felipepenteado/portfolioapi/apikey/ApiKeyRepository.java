package com.felipepenteado.portfolioapi.apikey;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByKeyHashAndRevokedFalse(String keyHash);

    boolean existsByLabel(String label);

    List<ApiKey> findAllByOrderByCreatedAtDesc();
}
