package com.auth0.play;

import com.auth0.AuthCache;
import com.auth0.AuthClient;
import com.auth0.DomainResolver;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.OptionalBinder;
import com.typesafe.config.Config;

import javax.inject.Singleton;
import java.util.Optional;

/**
 * Guice module that provides Auth0 authentication components for Play Framework.
 *
 * <p>Register this module in {@code application.conf}:
 * <pre>
 * play.modules.enabled += "com.auth0.play.Auth0Module"
 * </pre>
 *
 * <p>This module binds:
 * <ul>
 *   <li>{@link Auth0Config} — configuration from {@code auth0.*} HOCON properties</li>
 *   <li>{@link AuthClient} — the core authentication client</li>
 *   <li>{@link Auth0Filter} — HTTP filter for request authentication</li>
 * </ul>
 *
 * <p>To provide a custom {@link AuthCache} or {@link DomainResolver},
 * bind them in your own Guice module:
 * <pre>
 * OptionalBinder.newOptionalBinder(binder(), new TypeLiteral&lt;AuthCache&lt;Object&gt;&gt;() {})
 *     .setBinding().to(MyRedisCache.class);
 * </pre>
 */
public class Auth0Module extends AbstractModule {

    @Override
    protected void configure() {
        // Declare optional bindings — users can override in their own modules
        OptionalBinder.newOptionalBinder(binder(), new TypeLiteral<AuthCache<Object>>() {});
        OptionalBinder.newOptionalBinder(binder(), DomainResolver.class);
    }

    @Provides
    @Singleton
    public Auth0Config auth0Config(Config config,
                                   Optional<AuthCache<Object>> cache,
                                   Optional<DomainResolver> domainResolver) {
        return new Auth0Config(config, cache.orElse(null), domainResolver.orElse(null));
    }

    @Provides
    @Singleton
    public AuthClient authClient(Auth0Config auth0Config) {
        return AuthClient.from(auth0Config.getAuthOptions());
    }
}
