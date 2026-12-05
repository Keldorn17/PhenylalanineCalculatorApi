package com.keldorn.phenylalaninecalculatorapi.dto.dailyintake;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Builder;

import io.swagger.v3.oas.annotations.media.Schema;

@Builder
public record DailyIntakeResponse(
        @Schema(description = "Date of the daily intake") LocalDate date,
        @Schema(description = "Total consumed phenylalanine in mg") BigDecimal consumedPhenylalanine,
        @Schema(description = "User's daily phenylalanine limit in mg") BigDecimal dailyLimit,
        @Schema(description = "Summary of additional consumed nutrients for the day") DailyNutritionSummary nutrition,
        @Schema(description = "PKU-relevant ingredient warnings for foods consumed on this day")
        DailyIngredientWarnings warnings
) {}
