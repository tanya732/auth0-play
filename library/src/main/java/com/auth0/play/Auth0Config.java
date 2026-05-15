package com.auth0.play;

import com.auth0.AuthCache;
import com.auth0.DomainResolver;
import com.auth0.enums.DPoPMode;
import com.auth0.models.AuthOptions;
import com.typesafe.config.Config;

import java.util.Collections;
import java.util.List;

/**
 * Reads Auth0 configuration from Play's HOCON configuration (application.conf)
 * and builds an {@link AuthOptions} instance.
 *
 * <p>Configuration prefix: {@code auth0}
 *
 * <h3>Required configuration:</h3>
 * <pre>
 * auth0.domain = "your-tenant.auth0.com"   # OR auth0.domains = ["domain1", "domain2"]
 * auth0.audience = "https://your-api-identifier"
 * </pre>
 *
 * <h3>Optional configuration:</h3>
 * <pre>
 * auth0.dpop-mode = "ALLOWED"              # DISABLED, ALLOWED, REQUIRED (default: ALLOWED)
 * auth0.dpop-iat-offset-seconds = 300      # default: 300
 * auth0.dpop-iat-leeway-seconds = 30       # default: 30
 * auth0.cache-max-entries = 100            # default: 100
 * auth0.cache-ttl-seconds = 600            # default: 600
 * </pre>
 */
public class Auth0Config {

    private final AuthOptions authOptions;
    private final String domain;
    private final List<String> domains;
    private final String audience;
    private final DPoPMode dpopMode;
    private final long dpopIatOffsetSeconds;
    private final long dpopIatLeewaySeconds;
    private final int cacheMaxEntries;
    private final long cacheTtlSeconds;

    public Auth0Config(Config config, AuthCache<Object> cache, DomainResolver domainResolver) {
        Config auth0 = config.getConfig("auth0");

        this.audience = auth0.getString("audience");
        this.dpopMode = auth0.hasPath("dpop-mode")
                ? DPoPMode.valueOf(auth0.getString("dpop-mode"))
                : DPoPMode.ALLOWED;
        this.dpopIatOffsetSeconds = auth0.hasPath("dpop-iat-offset-seconds")
                ? auth0.getLong("dpop-iat-offset-seconds")
                : 300L;
        this.dpopIatLeewaySeconds = auth0.hasPath("dpop-iat-leeway-seconds")
                ? auth0.getLong("dpop-iat-leeway-seconds")
                : 30L;
        this.cacheMaxEntries = auth0.hasPath("cache-max-entries")
                ? auth0.getInt("cache-max-entries")
                : 100;
        this.cacheTtlSeconds = auth0.hasPath("cache-ttl-seconds")
                ? auth0.getLong("cache-ttl-seconds")
                : 600L;

        // Domain configuration: single domain, list of domains, or dynamic resolver
        if (auth0.hasPath("domains")) {
            this.domains = auth0.getStringList("domains");
            this.domain = this.domains.get(0);
        } else {
            this.domain = auth0.getString("domain");
            this.domains = Collections.singletonList(this.domain);
        }

        // Build AuthOptions
        AuthOptions.Builder builder;
        if (domainResolver != null) {
            builder = new AuthOptions.Builder().domainsResolver(domainResolver);
        } else if (this.domains.size() > 1) {
            builder = new AuthOptions.Builder().domains(this.domains);
        } else {
            builder = new AuthOptions.Builder().domain(this.domain);
        }

        builder.audience(this.audience)
                .dpopMode(this.dpopMode)
                .dpopIatOffsetSeconds(this.dpopIatOffsetSeconds)
                .dpopIatLeewaySeconds(this.dpopIatLeewaySeconds)
                .cacheMaxEntries(this.cacheMaxEntries)
                .cacheTtlSeconds(this.cacheTtlSeconds);

        if (cache != null) {
            builder.cache(cache);
        }

        this.authOptions = builder.build();
    }

    public AuthOptions getAuthOptions() {
        return authOptions;
    }

    public String getDomain() {
        return domain;
    }

    public List<String> getDomains() {
        return domains;
    }

    public String getAudience() {
        return audience;
    }

    public DPoPMode getDpopMode() {
        return dpopMode;
    }

    public long getDpopIatOffsetSeconds() {
        return dpopIatOffsetSeconds;
    }

    public long getDpopIatLeewaySeconds() {
        return dpopIatLeewaySeconds;
    }

    public int getCacheMaxEntries() {
        return cacheMaxEntries;
    }

    public long getCacheTtlSeconds() {
        return cacheTtlSeconds;
    }
}
