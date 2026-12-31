# Web frontend

## Decision

The web presentation lives inside the existing Spring Boot application under `com.jarvis.web`. Thymeleaf layouts and fragments provide responsive pages. Frontend libraries are referenced through pinned WebJars and require no Node build step. The API and mobile source trees remain unchanged.

## Current implementation

The web layer contains a responsive layout, navigation, dashboard, account, ledger and chat templates, shared fragments, local styles and scripts, a money and date formatter, a transaction form, and a presentation adapter that calls the existing domain services. `/` and `/login` serve a public sign-in page; browser-based Google authentication is not configured, so users must currently sign in through the mobile app. The development profile defines a sample dashboard at `/web-preview`.

The actual backend currently has `AgentService`, `AccountService`, `TransactionService` and `DashboardService`. The brief refers to `AgentOrchestrator`, action cards, streaming, wealth services, memory, settings and export features that are not present in the repository. The current transaction service supports creation, listing and deletion but has no edit or filtered export operation. The dashboard exposes a basic overview without category trends or budgets.

## Remaining integration

The sample dashboard uses illustrative values. The page templates and service adapter are not yet connected to authenticated web page routes. Google web login, session handling, the web identity integration and the associated security configuration are not implemented. The existing API configuration is unchanged.

The full ledger forms, chat submission routes, wealth pages, settings, streaming and complete translations remain to be integrated. Assistant content is displayed as escaped text in the chat template. The web feature cannot yet be considered ready for personal finance use.

## Verification

The backend compiled and seven Maven tests passed, including a dashboard template rendering test. The pinned WebJar assets were found in their resolved JARs. A temporary PostgreSQL 16 instance was used to start the application successfully after aligning fixed-width column mappings with the existing schema.

Web MVC tests confirm that `/` and `/login` render the public sign-in page and that the local CSS asset can be loaded without authentication. Browser sign-in and authenticated web flows remain unimplemented. Responsive layout checks at the requested viewport widths are still outstanding.
