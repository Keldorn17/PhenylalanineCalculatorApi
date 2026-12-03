package com.keldorn.phenylalaninecalculatorapi.dto.food;

import java.math.BigDecimal;

import lombok.Builder;

import io.swagger.v3.oas.annotations.media.Schema;

@Builder
public record FoodResponse(
        Long id,
        String name,
        @Schema(description = "Protein in grams per 100g") BigDecimal protein,
        @Schema(description = "Energy in kcal per 100g") BigDecimal calories,
        @Schema(description = "Phenylalanine in mg per 100g") BigDecimal phenylalanine,
        @Schema(description = "Total fat in grams per 100g") BigDecimal fat,
        @Schema(description = "Saturated fat in grams per 100g") BigDecimal saturatedFat,
        @Schema(description = "Total carbohydrates in grams per 100g") BigDecimal carbohydrates,
        @Schema(description = "Sugars in grams per 100g") BigDecimal sugars,
        @Schema(description = "Dietary fiber in grams per 100g") BigDecimal fiber,
        @Schema(description = "Salt in grams per 100g") BigDecimal salt,
        @Schema(description = "Sodium in mg per 100g") BigDecimal sodium,
        String foodTypeName,
        Integer multiplier,
        boolean canEdit,
        boolean isPrivate,
        @Schema(description = "Indicates whether the food contains aspartame") boolean containsAspartame,
        @Schema(description = "Indicates whether the food contains gelatin") boolean containsGelatin) {

    public FoodResponse(Long id, String name, BigDecimal protein, BigDecimal calories,
            BigDecimal phenylalanine, String foodTypeName, Integer multiplier,
            boolean canEdit, boolean isPrivate) {
        this(id, name, protein, calories, phenylalanine, null, null, null, null, null, null, null,
                foodTypeName, multiplier, canEdit, isPrivate, false, false);
    }

}
