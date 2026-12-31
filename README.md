# Jarvis

Jarvis is a chat-first personal finance app for tracking accounts, transactions and wealth. This repository is being built milestone by milestone; M0 provides the runnable backend and mobile shell.

## Prerequisites

- Java 21 and Maven 3.9+
- Node.js LTS (Expo SDK 58 requires Node 22.13 or newer)
- Docker with Compose
- Android Studio or Xcode for native builds; EAS CLI for cloud development builds

## Start the backend

1. Copy `.env.example` to `.env` and set a local PostgreSQL password.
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

Create an OpenAI API key and set `OPENAI_API_KEY`. `OPENAI_MODEL` selects a tool-calling model; the backend default is configurable when the agent integration lands.

## Tests

Backend tests: `cd backend && mvn test`. Mobile type check: `cd mobile && npm run typecheck`. Agent evaluations will be documented when M4 is implemented.
