export function formatMoney(amount: number, currency = 'BDT'): string {
  const formatted = new Intl.NumberFormat('en-BD', { maximumFractionDigits: 2, minimumFractionDigits: 0 }).format(amount);
  return currency === 'BDT' ? `৳${formatted}` : `${currency} ${formatted}`;
}
