import { useEffect } from 'react';
import { Tabs, router } from 'expo-router';
import { MaterialCommunityIcons } from '@expo/vector-icons';
import { useAuthStore } from '../../src/store/authStore';
import { jarvisTheme } from '../../src/theme/jarvisTheme';

export default function TabLayout() {
  const { user, ready } = useAuthStore();

  useEffect(() => {
    if (ready && !user) router.replace('/(auth)/login');
  }, [ready, user]);

  if (!ready || !user) return null;

  return (
    <Tabs
      screenOptions={{
        headerStyle: { backgroundColor: jarvisTheme.colors.background },
        headerTintColor: jarvisTheme.colors.onSurface,
        tabBarStyle: { backgroundColor: '#101722', borderTopColor: '#263241' },
        tabBarActiveTintColor: jarvisTheme.colors.primary,
        tabBarInactiveTintColor: '#8291A3',
      }}
    >
      <Tabs.Screen
        name="index"
        options={{
          title: 'Home',
          tabBarIcon: ({ color, size }) => (
            <MaterialCommunityIcons name="view-dashboard-outline" color={String(color)} size={size} />
          ),
        }}
      />
      <Tabs.Screen
        name="transactions"
        options={{
          title: 'Transactions',
          tabBarIcon: ({ color, size }) => (
            <MaterialCommunityIcons name="swap-horizontal" color={String(color)} size={size} />
          ),
        }}
      />
      <Tabs.Screen
        name="chat"
        options={{
          title: 'Chat',
          tabBarIcon: ({ color, size }) => (
            <MaterialCommunityIcons name="message-text-outline" color={String(color)} size={size} />
          ),
        }}
      />
      <Tabs.Screen
        name="investments"
        options={{
          title: 'Investments',
          tabBarIcon: ({ color, size }) => (
            <MaterialCommunityIcons name="chart-line" color={String(color)} size={size} />
          ),
        }}
      />
      <Tabs.Screen
        name="more"
        options={{
          title: 'More',
          tabBarIcon: ({ color, size }) => (
            <MaterialCommunityIcons name="dots-horizontal" color={String(color)} size={size} />
          ),
        }}
      />
    </Tabs>
  );
}
