import { useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { Button, Text } from 'react-native-paper';
import { router } from 'expo-router';
import { api } from '../../src/api/client';
import type { TokenResponse } from '../../src/api/types';
import { useAuthStore } from '../../src/store/authStore';

export default function LoginScreen() {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const setSession = useAuthStore((state) => state.setSession);

  const signIn = async () => {
    setBusy(true);
    setError('');

    try {
      // The native module is unavailable in Expo Go. Load it only when needed
      // so the login screen can still render in that environment.
      const { GoogleSignin, isSuccessResponse } = await import('@react-native-google-signin/google-signin');
      GoogleSignin.configure({
        webClientId: process.env.EXPO_PUBLIC_GOOGLE_WEB_CLIENT_ID,
        iosClientId: process.env.EXPO_PUBLIC_GOOGLE_IOS_CLIENT_ID,
        offlineAccess: false,
      });
      await GoogleSignin.hasPlayServices();
      const result = await GoogleSignin.signIn();
      if (!isSuccessResponse(result)) return;

      const idToken = result.data.idToken;
      if (!idToken) {
        throw new Error('Google did not return an ID token. Check the Web client ID.');
      }

      const response = await api.post<TokenResponse>('/auth/google', {
        idToken,
        deviceInfo: 'mobile',
      });
      await setSession(response.data);
      router.replace('/(tabs)');
    } catch (e) {
      const message = e instanceof Error ? e.message : '';
      setError(message.includes('RNGoogleSignin')
        ? 'Google sign-in needs a native development build. Run npm run android in the mobile folder.'
        : message || 'Sign-in failed. Please try again.');
    } finally {
      setBusy(false);
    }
  };

  return (
    <View style={styles.screen}>
      <Text variant="displaySmall" style={styles.logo}>JARVIS</Text>
      <Text variant="titleMedium" style={styles.tagline}>Your money, in conversation.</Text>
      <Button
        mode="contained"
        icon="google"
        loading={busy}
        disabled={busy}
        onPress={signIn}
        style={styles.button}
      >
        Continue with Google
      </Button>
      {error ? <Text accessibilityRole="alert" style={styles.error}>{error}</Text> : null}
    </View>
  );
}

const styles = StyleSheet.create({
  screen: {
    flex: 1,
    backgroundColor: '#070B12',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 28,
  },
  logo: { color: '#39D5E8', fontWeight: '700', letterSpacing: 5 },
  tagline: { color: '#A7B5C7', marginTop: 12, marginBottom: 40 },
  button: { width: '100%', borderRadius: 12, paddingVertical: 5 },
  error: { color: '#FF9C9C', marginTop: 18, textAlign: 'center' },
});
