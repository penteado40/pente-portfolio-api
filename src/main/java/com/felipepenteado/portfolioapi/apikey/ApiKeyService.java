package com.felipepenteado.portfolioapi.apikey;

import com.felipepenteado.portfolioapi.exception.DuplicateApiKeyLabelException;
import com.felipepenteado.portfolioapi.exception.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyGenerator apiKeyGenerator;

    public ApiKeyService(ApiKeyRepository apiKeyRepository, ApiKeyGenerator apiKeyGenerator) {
        this.apiKeyRepository = apiKeyRepository;
        this.apiKeyGenerator = apiKeyGenerator;
    }

    public ApiKeyCreatedResponse create(ApiKeyRequest request) {
        if (apiKeyRepository.existsByLabel(request.label())) {
            throw new DuplicateApiKeyLabelException("An API key with label '" + request.label() + "' already exists");
        }

        String rawKey = apiKeyGenerator.generateKey();

        ApiKey apiKey = new ApiKey();
        apiKey.setLabel(request.label());
        apiKey.setKeyHash(apiKeyGenerator.hash(rawKey));
        ApiKey saved = apiKeyRepository.save(apiKey);

        return new ApiKeyCreatedResponse(saved.getId(), saved.getLabel(), rawKey, saved.getCreatedAt());
    }

    public List<ApiKeyResponse> listAll() {
        return apiKeyRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(ApiKeyResponse::from)
                .toList();
    }

    public void revoke(Long id) {
        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No API key with id " + id));
        apiKey.setRevoked(true);
        apiKeyRepository.save(apiKey);
    }

    public boolean isValid(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            return false;
        }
        String hash = apiKeyGenerator.hash(rawKey);
        return apiKeyRepository.findByKeyHashAndRevokedFalse(hash).isPresent();
    }
}
