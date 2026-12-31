package com.jarvis.web.common;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatHelperTest {
    private final FormatHelper format = new FormatHelper();

    @Test
    void formatsBangladeshiAmounts() {
        assertEquals("৳1,50,000", format.money(new BigDecimal("150000"), "BDT"));
        assertEquals("−৳1,250.50", format.money(new BigDecimal("-1250.50"), "BDT"));
    }

    @Test
    void formatsDatesInRequestedTimezone() {
        assertEquals("2 Jan 2026", format.date(Instant.parse("2026-01-01T20:00:00Z"), "Asia/Dhaka"));
    }
}
