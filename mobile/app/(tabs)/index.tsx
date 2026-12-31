import { ScrollView, StyleSheet, View } from 'react-native';
import { ActivityIndicator, Card, Text } from 'react-native-paper';
import { useQuery } from '@tanstack/react-query';
import { getDashboardOverview } from '../../src/api/dashboard';
import { formatMoney } from '../../src/utils/money';

export default function HomeScreen() {
  const query = useQuery({
    queryKey: ['dashboard', 'overview'],
    queryFn: getDashboardOverview,
  });

  if (query.isLoading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator color="#39D5E8" />
      </View>
    );
  }

  if (query.isError) {
    return (
      <View style={styles.center}>
        <Text variant="titleMedium">Could not load your overview.</Text>
        <Text style={styles.muted} onPress={() => void query.refetch()}>
          Tap to try again
        </Text>
      </View>
    );
  }

  const data = query.data!;

  return (
    <ScrollView contentContainerStyle={styles.content}>
      <Text variant="headlineMedium" style={styles.title}>Good day.</Text>

      <Card style={styles.card}>
        <Card.Content>
          <Text variant="titleMedium">Net worth</Text>
          <Text variant="headlineMedium" style={styles.amount}>
            {formatMoney(data.netWorth, data.currency)}
          </Text>
        </Card.Content>
      </Card>

      <View style={styles.row}>
        <Card style={[styles.card, styles.half]}>
          <Card.Content>
            <Text variant="titleSmall">Bank</Text>
            <Text style={styles.amount}>
              {formatMoney(data.balancesByType.BANK ?? 0, data.currency)}
            </Text>
          </Card.Content>
        </Card>
        <Card style={[styles.card, styles.half]}>
          <Card.Content>
            <Text variant="titleSmall">Cash & wallets</Text>
            <Text style={styles.amount}>
              {formatMoney(
                (data.balancesByType.CASH ?? 0) + (data.balancesByType.MOBILE_WALLET ?? 0),
                data.currency,
              )}
            </Text>
          </Card.Content>
        </Card>
      </View>

      <Card style={styles.card}>
        <Card.Content>
          <Text variant="titleMedium">Today's spending</Text>
          <Text variant="headlineSmall" style={styles.amount}>
            {formatMoney(data.todaySpend, data.currency)}
          </Text>
        </Card.Content>
      </Card>

      <Card style={styles.card}>
        <Card.Content>
          <Text variant="titleMedium">This month</Text>
          <Text style={styles.muted}>Income  {formatMoney(data.monthIncome, data.currency)}</Text>
          <Text style={styles.muted}>Expenses  {formatMoney(data.monthExpense, data.currency)}</Text>
          <Text style={styles.muted}>Savings rate  {data.savingsRatePercent}%</Text>
        </Card.Content>
      </Card>

      <Card style={styles.card}>
        <Card.Content>
          <Text variant="titleMedium">Recent activity</Text>
          {data.recentTransactions.length ? (
            data.recentTransactions.slice(0, 5).map((transaction) => (
              <View key={transaction.id} style={styles.item}>
                <Text style={styles.itemTitle}>
                  {transaction.payee || transaction.note || transaction.type}
                </Text>
                <Text style={styles.muted}>
                  {transaction.type === 'EXPENSE' ? '−' : transaction.type === 'INCOME' ? '+' : ''}
                  {formatMoney(transaction.amount, transaction.currency)}
                </Text>
              </View>
            ))
          ) : (
            <Text style={styles.muted}>Your first transaction will show here.</Text>
          )}
        </Card.Content>
      </Card>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  center: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#070B12',
    gap: 8,
  },
  content: { padding: 20, gap: 14 },
  title: { color: '#E5EEF7' },
  card: { backgroundColor: '#101722', borderRadius: 16 },
  row: { flexDirection: 'row', gap: 12 },
  half: { flex: 1 },
  amount: { color: '#39D5E8', marginTop: 8 },
  muted: { color: '#9CAABD', marginTop: 8 },
  item: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    marginTop: 12,
    alignItems: 'center',
  },
  itemTitle: { color: '#E5EEF7' },
});
