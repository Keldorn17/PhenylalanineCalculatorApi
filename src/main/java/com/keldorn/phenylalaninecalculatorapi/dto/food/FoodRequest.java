package com.keldorn.phenylalaninecalculatorapi.dto.food;

import com.keldorn.phenylalaninecalculatorapi.annotation.AtLeastOnePresent;

import java.math.BigDecimal;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Builder;

import io.swagger.v3.oas.annotations.media.Schema;

@Builder
@AtLeastOnePresent
public record FoodRequest(
        @NotBlank String name,
        @NotNull @PositiveOrZero @Schema(description = "Protein in grams per 100g") BigDecimal protein,
        @NotNull @PositiveOrZero @Schema(description = "Energy in kcal per 100g") BigDecimal calories,
        @Nullable @PositiveOrZero @Schema(description = "Phenylalanine in mg per 100g") BigDecimal phenylalanine,
        @Nullable @PositiveOrZero @Schema(description = "Total fat in grams per 100g") BigDecimal fat,
        @Nullable @PositiveOrZero @Schema(description = "Saturated fat in grams per 100g") BigDecimal saturatedFat,
        @Nullable @PositiveOrZero @Schema(description = "Total carbohydrates in grams per 100g") BigDecimal carbohydrates,
        @Nullable @PositiveOrZero @Schema(description = "Sugars in grams per 100g") BigDecimal sugars,
        @Nullable @PositiveOrZero @Schema(description = "Dietary fiber in grams per 100g") BigDecimal fiber,
        @Nullable @PositiveOrZero @Schema(description = "Salt in grams per 100g") BigDecimal salt,
        @Nullable @PositiveOrZero @Schema(description = "Sodium in mg per 100g") BigDecimal sodium,
        @Nullable @PositiveOrZero Long foodTypeId,
        @Nullable Boolean isPrivate,
        @Nullable @Schema(description = "Indicates whether the food contains aspartame") Boolean containsAspartame,
        @Nullable @Schema(description = "Indicates whether the food contains gelatin") Boolean containsGelatin) {

    public FoodRequest(String name, BigDecimal protein, BigDecimal calories, BigDecimal phenylalanine,
            Long foodTypeId) {
        this(name, protein, calories, phenylalanine, null, null, null, null, null, null, null,
                foodTypeId, false, false, false);
    }

    public FoodRequest(String name, BigDecimal protein, BigDecimal calories, BigDecimal phenylalanine,
            Long foodTypeId, Boolean isPrivate) {
        this(name, protein, calories, phenylalanine, null, null, null, null, null, null, null,
                foodTypeId, isPrivate, false, false);
    }

}
