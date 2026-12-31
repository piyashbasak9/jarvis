import { View } from 'react-native';
import { Text } from 'react-native-paper';

export default function TransactionsScreen() {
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
      <Text variant="titleLarge">Transactions</Text>
      <Text style={{ color: '#9CAABD', marginTop: 8 }}>Your ledger will show here.</Text>
    </View>
  );
}
