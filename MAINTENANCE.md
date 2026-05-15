# Maintenance Guide — auth0-play

## Dependencies

| Dependency | Current Version | Update Frequency |
|-----------|-----------------|------------------|
| auth0-api-java (core SDK) | 1.0.0-beta.1 | Check weekly |
| Play Framework | 3.0.6 | Check monthly |
| Jackson | (managed by core SDK) | Via core SDK updates |
| java-jwt | (managed by core SDK) | Via core SDK updates |

## Updating the Core SDK

When `auth0-auth-java` releases a new version:

### Minor version update (e.g., 1.0.x → 1.1.0)

1. Read the core SDK changelog for new public APIs
2. Update version in `build.sbt`
3. Check if new `AuthOptions` builder methods need HOCON config mapping in `Auth0Config.java`
4. Add wrapper support for any new features (e.g., new exception types → error mapping)
5. Run existing tests: `sbt test`
6. Add tests for new features
7. Update README configuration reference table if new config keys added
8. Bump wrapper minor version

### Major version update (e.g., 1.x → 2.x)

1. Review breaking changes in core SDK release notes
2. Assess impact on:
   - `Auth0Config` (builder API changes)
   - `Auth0Filter` (request/response model changes)
   - `Auth0Action` (claims structure changes)
   - Exception mapping (new/removed exception classes)
3. Update wrapper internals
4. Run full test suite
5. May require wrapper major version bump
6. Write migration guide for wrapper users

## Updating Play Framework

When Play releases a new major version:

1. Check Guice / Jakarta inject compatibility
2. Check Filter API changes (Play has changed filter APIs between majors)
3. Check `Http.RequestHeader` / `TypedKey` API stability
4. Update `build.sbt` Play dependency version
5. Update sbt-plugin version in `project/plugins.sbt`
6. Run tests, fix compilation errors
7. Update example app

## Common Maintenance Tasks

### Adding support for a new AuthOptions parameter

1. Add HOCON key to `src/main/resources/reference.conf` with default value
2. Read it in `Auth0Config` constructor
3. Pass to builder in `Auth0Config`
4. Add getter method
5. Add test in `Auth0ConfigTest`
6. Update README table

### Adding a new exception mapping

1. Check the new exception's `getStatusCode()` — does it map to existing switch in `Auth0Filter.buildErrorResult()`?
2. If new status code needed, add case to switch
3. Add test in `Auth0FilterTest`

## Release Process

1. Update `CHANGELOG.md`
2. Update version in `build.sbt`
3. Run full test suite: `sbt test`
4. Tag release: `git tag v1.x.x`
5. Publish: `sbt publish`
6. Update version matrix in README

## Automated Checks (Recommended)

Set up a weekly GitHub Action that:
1. Checks Maven Central for new `com.auth0:auth0-api-java` versions
2. Opens an issue if a new version is detected
3. Runs the test suite against the new version in a matrix build
