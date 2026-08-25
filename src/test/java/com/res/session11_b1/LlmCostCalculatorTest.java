package com.res.session11_b1;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LlmCostCalculatorTest {

    private static final String MODEL = "gpt-4o-mini";

    @Test
    @DisplayName("Test Case 1: 15,000 input tokens, 1,200 output tokens")
    void testCalculateCost_Case1() {
        // Input cost  = (15,000 * 0.150) / 1,000,000 = 0.00225000
        // Output cost = (1,200 * 0.600) / 1,000,000  = 0.00072000
        // Total cost  = 0.00297000
        BigDecimal cost = LlmCostCalculator.calculateCost(15_000, 1_200, MODEL);
        String formatted = LlmCostCalculator.formatCost(cost);

        assertEquals(new BigDecimal("0.00297000"), cost);
        assertEquals("$0.00297000", formatted);
    }

    @Test
    @DisplayName("Test Case 2: 250,000 input tokens, 45,000 output tokens")
    void testCalculateCost_Case2() {
        // Input cost  = (250,000 * 0.150) / 1,000,000 = 0.03750000
        // Output cost = (45,000 * 0.600) / 1,000,000  = 0.02700000
        // Total cost  = 0.06450000
        BigDecimal cost = LlmCostCalculator.calculateCost(250_000, 45_000, MODEL);
        String formatted = LlmCostCalculator.formatCost(cost);

        assertEquals(new BigDecimal("0.06450000"), cost);
        assertEquals("$0.06450000", formatted);
    }

    @Test
    @DisplayName("Test TraceMetadata Serialization")
    void testTraceMetadataJson() {
        BigDecimal cost = LlmCostCalculator.calculateCost(15_000, 1_200, MODEL);
        TraceMetadata metadata = new TraceMetadata(
                "Payment-Gateway",
                "prod",
                "usr_10293",
                "sess_88392",
                MODEL,
                cost
        );

        assertEquals("prod", metadata.toMap().get("environment"));
        assertEquals("gpt-4o-mini", metadata.toMap().get("model"));
        assertEquals("0.00297000", metadata.toMap().get("estimatedCost"));
    }
}