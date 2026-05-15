# Changelog

## [1.0.0-beta.1] - 2026-05-14

### Added
- Initial release of Auth0 Play Framework SDK
- `Auth0Module` — Guice module for automatic wiring
- `Auth0Filter` — HTTP filter for JWT token validation
- `Auth0Action.RequireScope` — Action composition for scope-based authorization
- `Auth0Config` — HOCON configuration mapping to AuthOptions
- `Auth0HttpFilters` — Default filter chain with Auth0 authentication
- `Auth0Attrs` — Typed request attributes for AuthenticationContext
- DPoP support (DISABLED, ALLOWED, REQUIRED modes)
- Multi-Custom Domain support (static list and dynamic resolver)
- Pluggable cache backend via Guice binding
- Configurable path exclusions
- Example application with complete setup
