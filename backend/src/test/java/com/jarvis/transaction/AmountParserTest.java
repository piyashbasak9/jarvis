package com.jarvis.transaction;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AmountParserTest {
    @Test void parsesKNotation() {
        assertEquals(new BigDecimal("38000.00"), AmountParser.parse("38k"));
    }

    @Test void parsesLakhNotation() {
        assertEquals(new BigDecimal("150000.00"), AmountParser.parse("1.5 lakh"));
    }

    @Test void parsesBanglaDigitsAndUnit() {
        assertEquals(new BigDecimal("800.00"), AmountParser.parse("৮০০"));
    }

    @Test void rejectsOutOfRangeAmounts() {
        assertThrows(IllegalArgumentException.class, () -> AmountParser.parse("101 crore"));
    }
}
