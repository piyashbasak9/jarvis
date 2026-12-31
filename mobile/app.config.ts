import type { ExpoConfig } from 'expo/config';

const config: ExpoConfig = {
  name: 'Jarvis',
  slug: 'jarvis-finance',
  scheme: 'jarvis',
  version: '0.1.0',
  orientation: 'portrait',
  userInterfaceStyle: 'dark',
  plugins: ['expo-router', '@react-native-google-signin/google-signin', 'expo-secure-store', 'expo-local-authentication'],
  experiments: { typedRoutes: true },
  ios: { supportsTablet: true, bundleIdentifier: 'com.jarvis.finance' },
  android: { package: 'com.jarvis.finance' },
};

export default config;
