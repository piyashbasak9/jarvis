package com.jarvis.web.transaction;

import com.jarvis.transaction.TransactionDtos;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TransactionCsvExporter {
    public String export(List<TransactionDtos.Response> transactions) {
        StringBuilder csv = new StringBuilder("Date,Type,Amount,Currency,Account,Payee,Note\r\n");
        for (TransactionDtos.Response transaction : transactions) {
            csv.append(row(
                    transaction.occurredAt(),
                    transaction.type(),
                    transaction.amount(),
                    transaction.currency(),
                    transaction.accountId(),
                    transaction.payee(),
                    transaction.note()));
        }
        return csv.toString();
    }

    private String row(Object... values) {
        StringBuilder result = new StringBuilder();
        for (int index = 0; index < values.length; index++) {
            if (index > 0) result.append(',');
            String value = values[index] == null ? "" : values[index].toString();
            result.append('"').append(value.replace("\"", "\"\"")).append('"');
        }
        return result.append("\r\n").toString();
    }
}
