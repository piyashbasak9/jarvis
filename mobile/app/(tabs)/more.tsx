import { router } from 'expo-router';
import { View } from 'react-native';
import { Button, Text } from 'react-native-paper';
import { useAuthStore } from '../../src/store/authStore';

export default function MoreScreen() {
  const { user, logout } = useAuthStore();

  return (
    <View style={{ flex: 1, backgroundColor: '#070B12', padding: 24, gap: 12 }}>
      <Text variant="titleLarge">More</Text>
      <Text style={{ color: '#9CAABD' }}>{user?.email}</Text>
      <Text style={{ color: '#9CAABD', marginTop: 8 }}>
        Accounts, budgets, goals and settings will appear here.
      </Text>
      <Button
        mode="outlined"
        onPress={async () => {
          await logout();
          router.replace('/(auth)/login');
        }}
      >
        Log out
      </Button>
    </View>
  );
}
