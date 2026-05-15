package com.auth0.play;

import com.auth0.models.AuthOptions;
import com.auth0.models.DPoPMode;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Auth0ConfigTest {

    @Test
    void shouldBuildConfigWithSingleDomain() {
        Config config = createConfig(Map.of(
                "auth0.domain", "test.auth0.com",
                "auth0.audience", "https://api.example.com"
        ));

        Auth0Config auth0Config = new Auth0Config(config, null, null);

        assertThat(auth0Config.getDomain()).isEqualTo("test.auth0.com");
        assertThat(auth0Config.getAudience()).isEqualTo("https://api.example.com");
        assertThat(auth0Config.getDpopMode()).isEqualTo(DPoPMode.ALLOWED);
        assertThat(auth0Config.getCacheMaxEntries()).isEqualTo(100);
        assertThat(auth0Config.getCacheTtlSeconds()).isEqualTo(600L);
        assertThat(auth0Config.getAuthOptions()).isNotNull();
    }

    @Test
    void shouldBuildConfigWithMultipleDomains() {
        Map<String, Object> values = new HashMap<>();
        values.put("auth0.domains", java.util.List.of("domain1.auth0.com", "domain2.auth0.com"));
        values.put("auth0.audience", "https://api.example.com");
        Config config = ConfigFactory.parseMap(values).withFallback(ConfigFactory.defaultReference());

        Auth0Config auth0Config = new Auth0Config(config, null, null);

        assertThat(auth0Config.getDomains()).containsExactly("domain1.auth0.com", "domain2.auth0.com");
        assertThat(auth0Config.getDomain()).isEqualTo("domain1.auth0.com");
    }

    @Test
    void shouldBuildConfigWithCustomDpopMode() {
        Config config = createConfig(Map.of(
                "auth0.domain", "test.auth0.com",
                "auth0.audience", "https://api.example.com",
                "auth0.dpop-mode", "REQUIRED"
        ));

        Auth0Config auth0Config = new Auth0Config(config, null, null);

        assertThat(auth0Config.getDpopMode()).isEqualTo(DPoPMode.REQUIRED);
    }

    @Test
    void shouldBuildConfigWithCustomCacheSettings() {
        Config config = createConfig(Map.of(
                "auth0.domain", "test.auth0.com",
                "auth0.audience", "https://api.example.com",
                "auth0.cache-max-entries", 200,
                "auth0.cache-ttl-seconds", 1200
        ));

        Auth0Config auth0Config = new Auth0Config(config, null, null);

        assertThat(auth0Config.getCacheMaxEntries()).isEqualTo(200);
        assertThat(auth0Config.getCacheTtlSeconds()).isEqualTo(1200L);
    }

    @Test
    void shouldThrowWhenDomainMissing() {
        Config config = createConfig(Map.of(
                "auth0.audience", "https://api.example.com"
        ));

        assertThatThrownBy(() -> new Auth0Config(config, null, null))
                .isInstanceOf(com.typesafe.config.ConfigException.class);
    }

    @Test
    void shouldThrowWhenAudienceMissing() {
        Config config = createConfig(Map.of(
                "auth0.domain", "test.auth0.com"
        ));

        assertThatThrownBy(() -> new Auth0Config(config, null, null))
                .isInstanceOf(com.typesafe.config.ConfigException.class);
    }

    private Config createConfig(Map<String, Object> values) {
        return ConfigFactory.parseMap(values).withFallback(ConfigFactory.defaultReference());
    }
}
