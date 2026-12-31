# Architecture

Jarvis is a monorepo with an Expo Router client and a Spring Boot API. The backend owns all finance calculations and persistence. The mobile app calls versioned JSON endpoints; chat tooling will also call domain services on the server.

PostgreSQL is the source of truth. Flyway owns schema changes, and all user-owned data will be scoped by the authenticated user ID. The initial migration enables `pg_trgm` and creates the user foundation table.

## Milestone 0

The initial backend exposes health endpoints and runs Flyway on startup. The mobile app has a dark Material 3 theme and placeholder tabs for Home, Transactions, Chat, Investments and More. Later milestones fill in auth, ledger, dashboard and agent features.
