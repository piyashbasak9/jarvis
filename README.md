# Jarvis

Jarvis is a chat-first personal finance app for tracking accounts, transactions and wealth. This repository is being built milestone by milestone; M0 provides the runnable backend and mobile shell.

## Prerequisites

- Java 25 and Maven 3.9+
- Node.js LTS (Expo SDK 58 requires Node 22.13 or newer)
- Docker with Compose
- Android Studio or Xcode for native builds; EAS CLI for cloud development builds

## Run with one command

From the project root, run `./run.sh`. The script loads `.env`, locates or downloads Maven, and starts Spring Boot in the dev profile. PostgreSQL must already be running and the database settings in `.env` must match it. Java 25 or newer is required.

## Start the backend

1. Review `.env` and set a local PostgreSQL password. If the file does not exist, copy `.env.example` to `.env` first.
2. Start the database and backend: `docker compose up --build`.
3. Check `http://localhost:8080/actuator/health` or `http://localhost:8080/api/v1/health`.

To run Spring directly, start only PostgreSQL with `docker compose up -d postgres`, then run `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev`.

## Start the mobile app

```sh
npm install --prefix mobile
./run-mobile.sh
```

The launcher checks for Node.js 22.13 or newer and starts Expo from the mobile app directory. You can pass Expo CLI options through, for example `./run-mobile.sh --android`.

For native builds, run `npx expo prebuild` then `npx expo run:android` or `npx expo run:ios`. Google Sign-In will use a native module in M1, so it requires an Expo development build rather than Expo Go.

Set `EXPO_PUBLIC_API_URL` to the backend URL reachable from the device. For an Android emulator, the host machine is usually reachable at `http://10.0.2.2:8080/api/v1`.

## Google Cloud setup (M1)

Create an OAuth consent screen and OAuth client IDs for Web, Android, and iOS. For browser sign-in, add `http://localhost:8080` under the Web client's **Authorized JavaScript origins** (add your production HTTPS origin when deployed). Set that Web ID as `GOOGLE_WEB_CLIENT_ID` and include it in `GOOGLE_CLIENT_IDS`; it is the ID-token audience verified by the backend. Register the Android package name and debug/release keystore SHA-1 fingerprints. Register the iOS bundle ID and reversed client ID URL scheme. Add mobile client IDs to `GOOGLE_CLIENT_IDS` and configure the corresponding mobile `EXPO_PUBLIC_GOOGLE_*` variables.

The browser login exchanges the Google ID token with the backend and uses an HttpOnly session cookie. The web session is separate from the stateless mobile API bearer-token flow. For HTTPS deployments set `SESSION_COOKIE_SECURE=true`. OAuth consent screens in testing mode must list each allowed account as a test user.

## OpenAI setup (M4)

Set `OPENAI_BASE_URL`, `OPENAI_API_KEY`, and `OPENAI_MODEL` in `.env` to use an OpenAI-compatible service. Spring AI appends `/v1/chat/completions` to the base URL, so use the server address without the trailing `/v1`. Docker Compose passes these values to the backend. For a direct Maven run, export them in the shell first.

The configured model must support tool calling for Jarvis to record transactions through chat.

## Browser app

Open `http://localhost:8080` and sign in with the configured Google Web OAuth client. After login, use the dashboard to see balances and recent activity, Accounts to add bank/cash/wallet balances, Transactions to record or review ledger entries, and Chat to ask Jarvis finance questions or record activity in natural language. Chat replies stream as they are generated. The web app uses the existing backend services and shares the same account and transaction data as the API/mobile app.

The browser currently supports dashboard, accounts, transactions, and chat. Investments, debts, budgets, goals, recurring transactions, settings, and chat action cards are not yet implemented in the web interface.

## Tests

Backend tests: `cd backend && mvn test`. Mobile type check: `cd mobile && npm run typecheck`. Agent evaluations will be documented when M4 is implemented.

## Web presentation

The backend includes a Thymeleaf presentation layer and a development dashboard preview. See [docs/web.md](docs/web.md) for the current scope and remaining integration work.

With PostgreSQL and Maven available, run `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev`. The sample layout is at `http://localhost:8080/web-preview` when accessible through the application.
