package com.jarvis.web.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component("fmt")
public class FormatHelper {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH);

    public String money(BigDecimal amount, String currency) {
        if (amount == null) return "—";

        BigDecimal rounded = amount.setScale(2, RoundingMode.HALF_EVEN);
        String[] parts = rounded.abs().toPlainString().split("\\.");
        String whole = parts[0];
        StringBuilder grouped = new StringBuilder();

        for (int index = 0; index < whole.length(); index++) {
            int remaining = whole.length() - index;
            if (index > 0 && (remaining == 3 || (remaining > 3 && (remaining - 3) % 2 == 0))) {
                grouped.append(',');
            }
            grouped.append(whole.charAt(index));
        }

        String fraction = parts[1].equals("00") ? "" : "." + parts[1];
        String symbol = "BDT".equalsIgnoreCase(currency) ? "৳" : currency + " ";
        return (rounded.signum() < 0 ? "−" : "") + symbol + grouped + fraction;
    }

    public String date(Instant instant, String timezone) {
        if (instant == null) return "—";
        return DATE.withZone(ZoneId.of(timezone)).format(instant);
    }
}
