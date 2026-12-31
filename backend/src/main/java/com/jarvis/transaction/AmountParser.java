package com.jarvis.transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AmountParser {
    private static final Pattern AMOUNT = Pattern.compile("(?i)^\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(k|thousand|lakh|lac|লাখ|হাজার|million|crore|কোটি)?\\s*$");

    private static final Map<String, BigDecimal> MULTIPLIERS = Map.ofEntries(
            Map.entry("k", new BigDecimal("1000")),
            Map.entry("thousand", new BigDecimal("1000")),
            Map.entry("হাজার", new BigDecimal("1000")),
            Map.entry("lakh", new BigDecimal("100000")),
            Map.entry("lac", new BigDecimal("100000")),
            Map.entry("লাখ", new BigDecimal("100000")),
            Map.entry("million", new BigDecimal("1000000")),
            Map.entry("crore", new BigDecimal("10000000")),
            Map.entry("কোটি", new BigDecimal("10000000")));

    private AmountParser() {
    }

    public static BigDecimal parse(String input) {
        if (input == null)
            throw new IllegalArgumentException("Amount is required");
        StringBuilder digits = new StringBuilder(input.length());
        String bangla = "০১২৩৪৫৬৭৮৯";
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            int index = bangla.indexOf(c);
            digits.append(index >= 0 ? (char) ('0' + index) : c);
        }
        String normalized = digits.toString().replace(",", "").trim();
        Matcher matcher = AMOUNT.matcher(normalized);
        if (!matcher.matches())
            throw new IllegalArgumentException("Could not parse amount: " + input);
        BigDecimal value = new BigDecimal(matcher.group(1));
        String unit = matcher.group(2);
        if (unit != null)
            value = value.multiply(MULTIPLIERS.get(unit.toLowerCase()));
        if (value.signum() <= 0 || value.compareTo(new BigDecimal("1000000000")) > 0)
            throw new IllegalArgumentException("Amount must be positive and at most 1,000,000,000");
        return value.setScale(2, RoundingMode.HALF_EVEN);
    }
}
