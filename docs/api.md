# API notes

All implemented API paths use `/api/v1`. Auth endpoints are public; all other endpoints require the Jarvis access token.

- `POST /auth/google`, `POST /auth/refresh`, `POST /auth/logout`
- `GET/PATCH /me`
- `GET/POST/DELETE /accounts`
- `GET /categories`
- `GET/POST/DELETE /transactions`
- `GET /dashboard/overview`
- `GET/POST /chat/conversations`, `GET/POST /chat/conversations/{id}/messages`

Errors are returned as Spring `ProblemDetail` JSON. IDs are UUIDs. Amount fields use decimal numbers and timestamps use ISO-8601.
