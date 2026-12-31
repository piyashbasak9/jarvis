import { api } from './client';

export type DashboardOverview = {
  currency: string;
  netWorth: number;
  todaySpend: number;
  monthIncome: number;
  monthExpense: number;
  savingsRatePercent: number;
  balancesByType: Record<string, number>;
  recentTransactions: Array<{
    id: string;
    type: string;
    amount: number;
    currency: string;
    payee: string | null;
    note: string | null;
    occurredAt: string;
  }>;
};

export const getDashboardOverview = async () =>
  (await api.get<DashboardOverview>('/dashboard/overview')).data;
