# TextingApplication

Real-time topic-based messaging web application powered by **Spring Boot 3 (Java 21)**, **PostgreSQL + Flyway**, **Spring Security 6 + JWT**, **STOMP WebSocket**, and **Vue 3 + Quasar v2 + TypeScript + Pinia + vue-i18n (TR / EN)**.

## Quick Start (Docker Only — Zero Local Dependencies)

1. Copy the example environment file and configure strong secrets:

```bash
cp .env.example .env
# Edit .env and set a strong POSTGRES_PASSWORD and JWT_SECRET (min 32 chars)
```

2. Build and start the entire stack (PostgreSQL + Backend + Nginx/Frontend):

```bash
docker compose up -d --build
```

3. Open in your browser:
   - **Web App:** `http://localhost:3000`
   - **Swagger / OpenAPI UI:** `http://localhost:3000/swagger-ui/index.html`

4. Stop services:

```bash
docker compose down
# Add -v to also reset the PostgreSQL database volume
```

## Features
- **Authentication & Security:** Stateless Spring Security 6 + JWT with expiration, BCrypt (strength 12), Bean Validation (`@Valid`), strict CORS, STOMP `CONNECT` header JWT validation.
- **Database:** PostgreSQL 16 managed with Flyway schema migrations (`ddl-auto=validate`); H2 restricted strictly to unit/integration tests.
- **Topics & Real-Time Chat:** Server-side topic search & pagination, topic creation/ownership-protected deletion, like/unlike toggles, and live WebSocket messaging with auto-reconnect.
- **Modern UI/UX:** Quasar v2 + Vue 3 Composition API + Pinia, Dark/Light mode toggle, full **Turkish (TR)** and **English (EN)** localization, responsive layout.
