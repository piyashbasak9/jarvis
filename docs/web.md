# Web frontend

## Decision

The web presentation lives inside the existing Spring Boot application under `com.jarvis.web`. Thymeleaf layouts and fragments provide responsive pages. Frontend libraries are referenced through pinned WebJars and require no Node build step. The API and mobile source trees remain unchanged.

## Current implementation

The web layer contains a responsive layout, navigation, dashboard, account, ledger and chat templates, shared fragments, local styles and scripts, a money and date formatter, transaction and account forms, and presentation adapters that call existing domain services. `/` and `/login` serve Google Identity Services when `GOOGLE_WEB_CLIENT_ID` is configured. The browser exchanges the ID token with the existing auth service, then receives a server-side HttpOnly session. API requests remain stateless and require bearer tokens. Authenticated users can open the live dashboard at `/dashboard`, create accounts at `/accounts`, record and review transactions at `/transactions`, and use conversations at `/chat`; `/web-preview` remains a sample dashboard.

The actual backend currently has `AgentService`, `AccountService`, `TransactionService` and `DashboardService`. The web chat streams assistant response content over Server-Sent Events and persists the final reply. The brief refers to `AgentOrchestrator`, action cards, wealth services, memory, settings and export features that are not present in the repository. The current transaction service supports creation, date-range listing and deletion but has no edit or filtered export operation. The dashboard exposes a basic overview without category trends or budgets. Navigation intentionally only links to implemented pages; wealth-management pages are not yet implemented.

## Remaining integration

The sample dashboard at `/web-preview` uses illustrative values. Browser sessions and their HttpOnly cookies last up to 30 days, including across browser restarts; restarting the backend still clears in-memory sessions. HTTPS deployments must set `SESSION_COOKIE_SECURE=true`. The Web client ID must also be included in `GOOGLE_CLIENT_IDS` so the backend verifier accepts it.

Chat messages use the existing agent service and are displayed as escaped text. The chat page supports creating and switching conversations and shows streamed model output, but it does not yet show action cards or confirmations. Wealth pages, mobile streaming and complete translations remain to be integrated.

## Verification

The backend compiled and seven Maven tests passed, including a dashboard template rendering test. The pinned WebJar assets were found in their resolved JARs. A temporary PostgreSQL 16 instance was used to start the application successfully after aligning fixed-width column mappings with the existing schema.

Web MVC tests cover public login rendering, session creation, authenticated dashboard access, and isolation of the stateless API from browser sessions. Browser sign-in requires the Web OAuth client's authorized JavaScript origin to include the exact site origin. Responsive layout checks at the requested viewport widths are still outstanding.
