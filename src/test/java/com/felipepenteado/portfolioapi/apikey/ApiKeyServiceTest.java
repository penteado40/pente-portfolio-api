package com.felipepenteado.portfolioapi.apikey;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.felipepenteado.portfolioapi.exception.DuplicateApiKeyLabelException;
import com.felipepenteado.portfolioapi.exception.NotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ApiKeyServiceTest {

    private ApiKeyRepository apiKeyRepository;
    private ApiKeyService apiKeyService;

    @BeforeEach
    void setUp() {
        apiKeyRepository = mock(ApiKeyRepository.class);
        apiKeyService = new ApiKeyService(apiKeyRepository, new ApiKeyGenerator());
    }

    @Test
    void createsAKeyAndReturnsThePlaintextValueOnce() {
        given(apiKeyRepository.existsByLabel("frontend")).willReturn(false);
        given(apiKeyRepository.save(any(ApiKey.class))).willAnswer(invocation -> {
            ApiKey apiKey = invocation.getArgument(0);
            apiKey.setId(1L);
            return apiKey;
        });

        ApiKeyCreatedResponse response = apiKeyService.create(new ApiKeyRequest("frontend"));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.label()).isEqualTo("frontend");
        assertThat(response.value()).hasSize(64);
    }

    @Test
    void rejectsCreationWithADuplicateLabel() {
        given(apiKeyRepository.existsByLabel("frontend")).willReturn(true);

        assertThatThrownBy(() -> apiKeyService.create(new ApiKeyRequest("frontend")))
                .isInstanceOf(DuplicateApiKeyLabelException.class);

        verify(apiKeyRepository, never()).save(any());
    }

    @Test
    void validatesAKeyThatMatchesANonRevokedHash() {
        ApiKeyGenerator generator = new ApiKeyGenerator();
        String rawKey = generator.generateKey();
        ApiKey stored = new ApiKey();
        stored.setKeyHash(generator.hash(rawKey));
        given(apiKeyRepository.findByKeyHashAndRevokedFalse(generator.hash(rawKey))).willReturn(Optional.of(stored));

        ApiKeyService service = new ApiKeyService(apiKeyRepository, generator);

        assertThat(service.isValid(rawKey)).isTrue();
    }

    @Test
    void rejectsAKeyThatDoesNotMatchAnyStoredHash() {
        given(apiKeyRepository.findByKeyHashAndRevokedFalse(any())).willReturn(Optional.empty());

        assertThat(apiKeyService.isValid("some-unknown-key")).isFalse();
    }

    @Test
    void rejectsANullOrBlankKeyWithoutHittingTheRepository() {
        assertThat(apiKeyService.isValid(null)).isFalse();
        assertThat(apiKeyService.isValid("")).isFalse();

        verify(apiKeyRepository, never()).findByKeyHashAndRevokedFalse(any());
    }

    @Test
    void revokesAnExistingKey() {
        ApiKey apiKey = new ApiKey();
        apiKey.setId(1L);
        given(apiKeyRepository.findById(1L)).willReturn(Optional.of(apiKey));

        apiKeyService.revoke(1L);

        assertThat(apiKey.isRevoked()).isTrue();
        verify(apiKeyRepository).save(apiKey);
    }

    @Test
    void throwsNotFoundWhenRevokingAnUnknownKey() {
        given(apiKeyRepository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> apiKeyService.revoke(99L)).isInstanceOf(NotFoundException.class);
    }
}
