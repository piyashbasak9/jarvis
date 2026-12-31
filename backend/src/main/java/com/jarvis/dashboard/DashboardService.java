package com.jarvis.dashboard;

import com.jarvis.account.Account;
import com.jarvis.account.AccountRepository;
import com.jarvis.transaction.FinanceTransaction;
import com.jarvis.transaction.TransactionDtos;
import com.jarvis.transaction.TransactionRepository;
import com.jarvis.user.User;
import com.jarvis.user.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class DashboardService {
    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final UserRepository users;

    public DashboardService(AccountRepository accounts, TransactionRepository transactions, UserRepository users) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public Overview overview(UUID userId) {
        User user = users.findById(userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        ZoneId zone = ZoneId.of(user.getTimezone());
        LocalDate today = LocalDate.now(zone);
        Instant dayStart = today.atStartOfDay(zone).toInstant();
        Instant monthStart = today.with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay(zone).toInstant();
        List<Account> accts = accounts.findAllByUserIdAndDeletedAtIsNullOrderBySortOrderAscNameAsc(userId);
        List<FinanceTransaction> txs = transactions.findAllByUserIdAndDeletedAtIsNull(userId);
        BigDecimal spend = BigDecimal.ZERO, income = BigDecimal.ZERO, monthSpend = BigDecimal.ZERO, monthIncome = BigDecimal.ZERO;
        for (FinanceTransaction tx : txs) {
            if (tx.getType().equals("TRANSFER"))
                continue;
            boolean isToday = !tx.getOccurredAt().isBefore(dayStart) && tx.getOccurredAt().isBefore(dayStart.plusSeconds(86400));
            boolean thisMonth = !tx.getOccurredAt().isBefore(monthStart);
            if (tx.getType().equals("EXPENSE")) {
                if (isToday)
                    spend = spend.add(tx.getAmount());
                if (thisMonth)
                    monthSpend = monthSpend.add(tx.getAmount());
            }
            if (tx.getType().equals("INCOME")) {
                if (thisMonth)
                    monthIncome = monthIncome.add(tx.getAmount());
            }
        }
        Map<String, BigDecimal> byType = accts.stream()
                .collect(Collectors.groupingBy(
                        Account::getType,
                        Collectors.mapping(
                                Account::getCurrentBalance,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));

        BigDecimal netWorth = accts.stream()
                .map(account -> account.isCreditCard()
                        ? account.getCurrentBalance().negate()
                        : account.getCurrentBalance())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal savingsRate = monthIncome.signum() == 0
                ? BigDecimal.ZERO
                : monthIncome.subtract(monthSpend)
                        .multiply(new BigDecimal("100"))
                        .divide(monthIncome, 2, RoundingMode.HALF_EVEN);
        List<TransactionDtos.Response> recent = txs.stream()
                .sorted(Comparator.comparing(FinanceTransaction::getOccurredAt).reversed())
                .limit(10)
                .map(TransactionDtos::from)
                .toList();
        return new Overview(
                user.getBaseCurrency(),
                netWorth,
                spend,
                monthIncome,
                monthSpend,
                savingsRate,
                byType,
                recent);
    }

    public record Overview(
            String currency,
            BigDecimal netWorth,
            BigDecimal todaySpend,
            BigDecimal monthIncome,
            BigDecimal monthExpense,
            BigDecimal savingsRatePercent,
            Map<String, BigDecimal> balancesByType,
            List<TransactionDtos.Response> recentTransactions) {
    }
}
