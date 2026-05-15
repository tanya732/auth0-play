# Auth0 Play Framework SDK

A Play Framework integration for the [auth0-auth-java](https://github.com/auth0/auth0-auth-java) SDK, providing JWT token validation, DPoP support, and scope-based authorization for Play 3.0+ applications.

## Features

- **JWT Validation** — Automatic token validation via JWKS discovery
- **DPoP Support (RFC 9449)** — Three modes: DISABLED, ALLOWED, REQUIRED
- **Multi-Custom Domain** — Support for multiple Auth0 domains/issuers
- **Scope-based Authorization** — `@RequireScope` action composition annotation
- **Pluggable Cache** — Custom cache backends via Guice binding
- **Framework-native** — Guice DI, HOCON config, Play filters

## Installation

Add to your `build.sbt`:

```scala
libraryDependencies += "com.auth0" % "auth0-play" % "1.0.0-beta.1"
```

## Quick Start

### 1. Enable the module

In `application.conf`:

```hocon
play.modules.enabled += "com.auth0.play.Auth0Module"
play.http.filters = "com.auth0.play.Auth0HttpFilters"
```

### 2. Configure Auth0

```hocon
auth0 {
  domain = ${AUTH0_DOMAIN}
  audience = ${AUTH0_AUDIENCE}

  # Optional
  dpop-mode = "ALLOWED"           # DISABLED, ALLOWED, REQUIRED
  excluded-paths = ["/health", "/public"]
}
```

### 3. Access authentication context in controllers

```java
public class ApiController extends Controller {

    public Result secured(Http.Request request) {
        AuthenticationContext ctx = request.attrs().get(Auth0Attrs.AUTHENTICATION_CONTEXT);
        String sub = (String) ctx.getClaims().get("sub");
        return ok("Hello " + sub);
    }
}
```

### 4. Require specific scopes

```java
@Auth0Action.RequireScope("read:messages")
public Result messages(Http.Request request) {
    // Only reached if token has "read:messages" scope
    return ok("Protected content");
}

@Auth0Action.RequireScope(value = {"read:users", "admin"}, matchAll = true)
public Result admin(Http.Request request) {
    // Requires ALL listed scopes
    return ok("Admin content");
}
```

## Configuration Reference

| Property | Required | Default | Description |
|----------|----------|---------|-------------|
| `auth0.domain` | Yes* | — | Auth0 tenant domain |
| `auth0.domains` | Yes* | — | Multiple domains (MCD) |
| `auth0.audience` | Yes | — | API identifier |
| `auth0.dpop-mode` | No | `ALLOWED` | DPoP mode |
| `auth0.dpop-iat-offset-seconds` | No | `300` | DPoP iat offset |
| `auth0.dpop-iat-leeway-seconds` | No | `30` | DPoP iat leeway |
| `auth0.cache-max-entries` | No | `100` | Cache max entries |
| `auth0.cache-ttl-seconds` | No | `600` | Cache TTL |
| `auth0.excluded-paths` | No | `[]` | Paths to skip auth |

*Either `domain` or `domains` must be provided.

## Advanced Usage

### Custom Cache Backend

Bind your own `AuthCache` implementation via Guice:

```java
public class AppModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(new TypeLiteral<AuthCache<Object>>() {})
            .to(RedisCacheAdapter.class);
    }
}
```

### Dynamic Domain Resolution

For multi-tenant setups with dynamic domain resolution:

```java
public class AppModule extends AbstractModule {
    @Provides
    @Singleton
    public DomainResolver domainResolver() {
        return requestInfo -> {
            // Resolve domains based on request context
            return List.of("tenant1.auth0.com", "tenant2.auth0.com");
        };
    }
}
```

### Composing with Other Filters

```java
public class Filters extends DefaultHttpFilters {
    @Inject
    public Filters(Auth0Filter auth0Filter, LoggingFilter loggingFilter) {
        super(loggingFilter, auth0Filter);
    }
}
```

## Version Compatibility

| auth0-play | auth0-auth-java | Play Framework | Java |
|------------|-----------------|----------------|------|
| 1.0.0-beta.1 | 1.0.0-beta.1 | 3.0.x | 17+ |

## License

MIT — see [LICENSE](LICENSE).
