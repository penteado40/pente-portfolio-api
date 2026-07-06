package com.felipepenteado.portfolioapi.apikey;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class ApiKeyRepositoryTest {

    @Autowired
    private ApiKeyRepository apiKeyRepository;

    @Test
    void findsANonRevokedKeyByHash() {
        ApiKey apiKey = new ApiKey();
        apiKey.setLabel("frontend");
        apiKey.setKeyHash("abc123");
        apiKeyRepository.save(apiKey);

        assertThat(apiKeyRepository.findByKeyHashAndRevokedFalse("abc123")).isPresent();
    }

    @Test
    void doesNotFindARevokedKeyByHash() {
        ApiKey apiKey = new ApiKey();
        apiKey.setLabel("frontend");
        apiKey.setKeyHash("abc123");
        apiKey.setRevoked(true);
        apiKeyRepository.save(apiKey);

        assertThat(apiKeyRepository.findByKeyHashAndRevokedFalse("abc123")).isEmpty();
    }

    @Test
    void detectsAnExistingLabel() {
        ApiKey apiKey = new ApiKey();
        apiKey.setLabel("frontend");
        apiKey.setKeyHash("abc123");
        apiKeyRepository.save(apiKey);

        assertThat(apiKeyRepository.existsByLabel("frontend")).isTrue();
        assertThat(apiKeyRepository.existsByLabel("something-else")).isFalse();
    }
}
