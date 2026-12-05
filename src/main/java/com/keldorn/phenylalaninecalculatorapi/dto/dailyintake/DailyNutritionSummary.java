package com.keldorn.phenylalaninecalculatorapi.dto.dailyintake;

import java.math.BigDecimal;
import java.math.RoundingMode;

import lombok.Builder;

import io.swagger.v3.oas.annotations.media.Schema;

@Builder
public record DailyNutritionSummary(
        @Schema(description = "Total consumed energy in kcal") BigDecimal calories,
        @Schema(description = "Total consumed protein in grams") BigDecimal protein,
        @Schema(description = "Total consumed fat in grams") BigDecimal fat,
        @Schema(description = "Total consumed saturated fat in grams") BigDecimal saturatedFat,
        @Schema(description = "Total consumed carbohydrates in grams") BigDecimal carbohydrates,
        @Schema(description = "Total consumed sugars in grams") BigDecimal sugars,
        @Schema(description = "Total consumed dietary fiber in grams") BigDecimal fiber,
        @Schema(description = "Total consumed salt in grams") BigDecimal salt,
        @Schema(description = "Total consumed sodium in mg") BigDecimal sodium
) {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    public static DailyNutritionSummary empty() {
        return new DailyNutritionSummary(ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO);
    }

}
