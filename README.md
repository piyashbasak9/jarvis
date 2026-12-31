# Jarvis

Jarvis is a chat-first personal finance app for tracking accounts, transactions and wealth. This repository is being built milestone by milestone; M0 provides the runnable backend and mobile shell.

## Prerequisites

- Java 21 and Maven 3.9+
- Node.js LTS (Expo SDK 58 requires Node 22.13 or newer)
- Docker with Compose
- Android Studio or Xcode for native builds; EAS CLI for cloud development builds

## Run with one command

From the project root, run `./run.sh`. The script loads `.env`, locates or downloads Maven, and starts Spring Boot in the dev profile. PostgreSQL must already be running and the database settings in `.env` must match it. Java 21 or newer is required.

## Start the backend

1. Review `.env` and set a local PostgreSQL password. If the file does not exist, copy `.env.example` to `.env` first.
2. Start the database and backend: `docker compose up --build`.
3. Check `http://localhost:8080/actuator/health` or `http://localhost:8080/api/v1/health`.

To run Spring directly, start only PostgreSQL with `docker compose up -d postgres`, then run `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev`.

## Start the mobile app

```sh
cd mobile
npm install
npx expo install --fix
npx expo start
```

For native builds, run `npx expo prebuild` then `npx expo run:android` or `npx expo run:ios`. Google Sign-In will use a native module in M1, so it requires an Expo development build rather than Expo Go.

Set `EXPO_PUBLIC_API_URL` to the backend URL reachable from the device. For an Android emulator, the host machine is usually reachable at `http://10.0.2.2:8080/api/v1`.

## Google Cloud setup (M1)

Create an OAuth consent screen and OAuth client IDs for Web, Android, and iOS. The Web client ID is also the ID token audience used by `webClientId`. Register the Android package name and debug/release keystore SHA-1 fingerprints. Register the iOS bundle ID and reversed client ID URL scheme. Add all client IDs to `GOOGLE_CLIENT_IDS` and mobile client IDs to the `EXPO_PUBLIC_GOOGLE_*` variables.

## OpenAI setup (M4)

Set `OPENAI_BASE_URL`, `OPENAI_API_KEY`, and `OPENAI_MODEL` in `.env` to use an OpenAI-compatible service. Spring AI appends `/v1/chat/completions` to the base URL, so use the server address without the trailing `/v1`. Docker Compose passes these values to the backend. For a direct Maven run, export them in the shell first.

The configured model must support tool calling for Jarvis to record transactions through chat.

## Tests

Backend tests: `cd backend && mvn test`. Mobile type check: `cd mobile && npm run typecheck`. Agent evaluations will be documented when M4 is implemented.

## Web presentation

The backend includes a Thymeleaf presentation layer and a development dashboard preview. See [docs/web.md](docs/web.md) for the current scope and remaining integration work.

With PostgreSQL and Maven available, run `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev`. The sample layout is at `http://localhost:8080/web-preview` when accessible through the application.
