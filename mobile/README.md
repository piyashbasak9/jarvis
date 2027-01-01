# Jarvis mobile

From the repository root, install dependencies and start the mobile frontend with:

```sh
npm install --prefix mobile
./run-mobile.sh
```

The launcher requires Node.js 22.13 or newer and forwards additional arguments to Expo, such as `./run-mobile.sh --android`. Run `npx expo install --fix` from this directory to align native module versions with SDK 58. Configure `EXPO_PUBLIC_API_URL` and Google client IDs before using login. Native Google Sign-In requires a development build.
