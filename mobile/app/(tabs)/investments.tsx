import { View } from 'react-native';
import { Text } from 'react-native-paper';

export default function InvestmentsScreen() {
  return (
    <View
      style={{
        flex: 1,
        justifyContent: 'center',
        alignItems: 'center',
        backgroundColor: '#070B12',
        padding: 24,
      }}
    >
      <Text variant="titleLarge">Investments</Text>
      <Text style={{ color: '#9CAABD', marginTop: 8 }}>Your portfolio will show here.</Text>
    </View>
  );
}
