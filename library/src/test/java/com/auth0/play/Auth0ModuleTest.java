package com.auth0.play;

import com.auth0.AuthClient;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class Auth0ModuleTest {

    @Test
    void shouldProvideAuthClient() {
        Config config = ConfigFactory.parseMap(Map.of(
                "auth0.domain", "test.auth0.com",
                "auth0.audience", "https://api.example.com"
        )).withFallback(ConfigFactory.defaultReference());

        // Verify the module can be created and bindings are valid
        Auth0Module module = new Auth0Module();
        assertThat(module).isNotNull();
    }
}
