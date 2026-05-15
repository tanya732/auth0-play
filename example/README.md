# Auth0 Play Framework SDK — Example Application

A minimal Play Framework API demonstrating Auth0 token validation with the `auth0-play` SDK.

## Prerequisites

- Java 17+
- sbt 1.10+
- An Auth0 account with an API configured

## Quick Start

### 1. Configure environment

```bash
cp .env.example .env
```

Edit `.env` and fill in your Auth0 values:

| Variable | Description | Where to find |
|----------|-------------|---------------|
| `AUTH0_DOMAIN` | Your Auth0 tenant domain | Auth0 Dashboard → Settings |
| `AUTH0_AUDIENCE` | API identifier | Auth0 Dashboard → APIs → Your API |

### 2. Load environment and run

From the **project root** (`auth0-play/`):

```bash
cd example && source .env && cd .. && sbt "example/run"
```

Or export them individually:

```bash
export AUTH0_DOMAIN=your-tenant.auth0.com
export AUTH0_AUDIENCE=https://your-api-identifier
sbt "example/run"
```

The server starts at `http://localhost:9000`.

## Endpoints

| Method | Path | Auth Required | Scope Required |
|--------|------|---------------|----------------|
| GET | `/` | No | — |
| GET | `/health` | No | — |
| GET | `/public` | No | — |
| GET | `/api/messages` | Yes | — |
| GET | `/api/messages/admin` | Yes | `read:admin-messages` |
| GET | `/api/profile` | Yes | — |

## Testing with curl

```bash
# Public endpoint (no token needed)
curl http://localhost:9000/public

# Protected endpoint (requires access token)
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" http://localhost:9000/api/messages

# Admin endpoint (requires token with read:admin-messages scope)
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" http://localhost:9000/api/messages/admin

# Profile (returns token claims)
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" http://localhost:9000/api/profile
```

## Getting an Access Token

Use the Auth0 CLI or make a client credentials request:

```bash
curl --request POST \
  --url "https://YOUR_DOMAIN/oauth/token" \
  --header "content-type: application/json" \
  --data '{
    "client_id": "YOUR_CLIENT_ID",
    "client_secret": "YOUR_CLIENT_SECRET",
    "audience": "YOUR_AUDIENCE",
    "grant_type": "client_credentials"
  }'
```
