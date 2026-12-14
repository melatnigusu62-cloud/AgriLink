package com.agrilink.domain.rule;

import com.agrilink.domain.exception.InsufficientStockException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PricingAndStockTest {

    @Test
    void stockDeltaRejectsNegativeOutcome() {
        assertEquals(new BigDecimal("15"), StockPolicy.applyDelta(new BigDecimal("20"), new BigDecimal("-5"), "Teff"));
        assertThrows(InsufficientStockException.class, () ->
                StockPolicy.applyDelta(new BigDecimal("20"), new BigDecimal("-25"), "Teff"));
    }

    @Test
    void lowStockChecksThresholdInclusive() {
        assertTrue(StockPolicy.isLowStock(new BigDecimal("5"), 5));
        assertFalse(StockPolicy.isLowStock(new BigDecimal("6"), 5));
    }
}
