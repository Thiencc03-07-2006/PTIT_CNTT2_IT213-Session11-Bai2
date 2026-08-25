package com.res.session11_b1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

public final class LlmCostCalculator {

    private static final BigDecimal ONE_MILLION = new BigDecimal("1000000");
    private static final int CALCULATION_SCALE = 12;
    private static final int DISPLAY_SCALE = 8;

    // Pricing for gpt-4o-mini (USD / 1M tokens)
    private static final BigDecimal GPT_4O_MINI_INPUT_PRICE = new BigDecimal("0.150");
    private static final BigDecimal GPT_4O_MINI_OUTPUT_PRICE = new BigDecimal("0.600");

    private LlmCostCalculator() {
        // Utility class
    }

    public static BigDecimal calculateCost(long inputTokens, long outputTokens, String model) {
        if (inputTokens < 0 || outputTokens < 0) {
            throw new IllegalArgumentException("Token counts cannot be negative.");
        }

        BigDecimal inputPricePerMillion;
        BigDecimal outputPricePerMillion;

        if ("gpt-4o-mini".equalsIgnoreCase(model)) {
            inputPricePerMillion = GPT_4O_MINI_INPUT_PRICE;
            outputPricePerMillion = GPT_4O_MINI_OUTPUT_PRICE;
        } else {
            throw new UnsupportedOperationException("Pricing model not configured: " + model);
        }

        BigDecimal inputTokensBd = BigDecimal.valueOf(inputTokens);
        BigDecimal outputTokensBd = BigDecimal.valueOf(outputTokens);

        // Nhân số lượng token với đơn giá trước, sau đó mới chia 1.000.000 với scale 12
        BigDecimal inputCost = inputTokensBd
                .multiply(inputPricePerMillion)
                .divide(ONE_MILLION, CALCULATION_SCALE, RoundingMode.HALF_UP);

        BigDecimal outputCost = outputTokensBd
                .multiply(outputPricePerMillion)
                .divide(ONE_MILLION, CALCULATION_SCALE, RoundingMode.HALF_UP);

        // Cộng và làm tròn về đúng scale 8 (định dạng 8 chữ số thập phân)
        return inputCost.add(outputCost).setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);
    }

    public static String formatCost(BigDecimal cost) {
        if (cost == null) {
            return "$0.00000000";
        }
        DecimalFormat df = new DecimalFormat("$0.00000000");
        df.setRoundingMode(RoundingMode.HALF_UP);
        return df.format(cost);
    }
}