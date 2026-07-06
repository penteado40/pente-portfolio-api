package com.felipepenteado.portfolioapi.apikey;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ApiKeyGeneratorTest {

    private final ApiKeyGenerator apiKeyGenerator = new ApiKeyGenerator();

    @Test
    void generatesA64CharacterHexKey() {
        String key = apiKeyGenerator.generateKey();

        assertThat(key).hasSize(64);
        assertThat(key).matches("[0-9a-f]{64}");
    }

    @Test
    void generatesUniqueKeysAcrossManyCalls() {
        long distinctCount = IntStream.range(0, 1000)
                .mapToObj(i -> apiKeyGenerator.generateKey())
                .distinct()
                .count();

        assertThat(distinctCount).isEqualTo(1000);
    }

    @Test
    void hashingIsDeterministic() {
        String hash1 = apiKeyGenerator.hash("some-raw-key");
        String hash2 = apiKeyGenerator.hash("some-raw-key");

        assertThat(hash1).isEqualTo(hash2);
    }

    @Test
    void differentKeysProduceDifferentHashes() {
        String hash1 = apiKeyGenerator.hash("key-one");
        String hash2 = apiKeyGenerator.hash("key-two");

        assertThat(hash1).isNotEqualTo(hash2);
    }

    @Test
    void hashIsA64CharacterHexString() {
        String hash = apiKeyGenerator.hash("some-raw-key");

        assertThat(hash).hasSize(64);
        assertThat(hash).matches("[0-9a-f]{64}");
    }
}
