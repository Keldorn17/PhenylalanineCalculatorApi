package com.keldorn.phenylalaninecalculatorapi.mapper;

import com.keldorn.phenylalaninecalculatorapi.dto.dailyintake.DailyIngredientWarnings;
import com.keldorn.phenylalaninecalculatorapi.dto.dailyintake.DailyIntakeResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.dailyintake.DailyNutritionSummary;
import com.keldorn.phenylalaninecalculatorapi.repository.projection.DailyIntakeProjection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface DailyIntakeMapper {

    int NUTRIENT_SCALE = 2;

    DailyIntakeMapper INSTANCE = Mappers.getMapper(DailyIntakeMapper.class);

    @Mapping(source = "date", target = "date")
    @Mapping(source = "dailyLimit", target = "dailyLimit")
    @Mapping(target = "consumedPhenylalanine", expression = "java(resolveConsumedPhenylalanine(intake))")
    @Mapping(target = "nutrition",
            expression = "java(intake != null ? toNutritionSummary(intake) : DailyNutritionSummary.empty())")
    @Mapping(target = "warnings",
            expression = "java(intake != null ? toIngredientWarnings(intake) : DailyIngredientWarnings.none())")
    DailyIntakeResponse toModel(LocalDate date, DailyIntakeProjection intake, BigDecimal dailyLimit);

    @Mapping(source = "fat", target = "fat", qualifiedByName = "normalizeNutrient")
    @Mapping(source = "salt", target = "salt", qualifiedByName = "normalizeNutrient")
    @Mapping(source = "fiber", target = "fiber", qualifiedByName = "normalizeNutrient")
    @Mapping(source = "sugars", target = "sugars", qualifiedByName = "normalizeNutrient")
    @Mapping(source = "sodium", target = "sodium", qualifiedByName = "normalizeNutrient")
    @Mapping(source = "protein", target = "protein", qualifiedByName = "normalizeNutrient")
    @Mapping(source = "calories", target = "calories", qualifiedByName = "normalizeNutrient")
    @Mapping(source = "saturatedFat", target = "saturatedFat", qualifiedByName = "normalizeNutrient")
    @Mapping(source = "carbohydrates", target = "carbohydrates", qualifiedByName = "normalizeNutrient")
    DailyNutritionSummary toNutritionSummary(DailyIntakeProjection intake);

    @Mapping(source = "gelatinEntryCount", target = "gelatinEntryCount", qualifiedByName = "toCount")
    @Mapping(source = "aspartameEntryCount", target = "aspartameEntryCount", qualifiedByName = "toCount")
    @Mapping(target = "containsGelatin", expression = "java(toCount(intake.getGelatinEntryCount()) > 0)")
    @Mapping(target = "containsAspartame", expression = "java(toCount(intake.getAspartameEntryCount()) > 0)")
    DailyIngredientWarnings toIngredientWarnings(DailyIntakeProjection intake);

    default BigDecimal resolveConsumedPhenylalanine(DailyIntakeProjection intake) {
        return intake != null && intake.getConsumedPhenylalanine() != null
                ? intake.getConsumedPhenylalanine()
                : BigDecimal.ZERO;
    }

    @Named("normalizeNutrient")
    default BigDecimal normalizeNutrient(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO).setScale(NUTRIENT_SCALE, RoundingMode.HALF_UP);
    }

    @Named("toCount")
    default long toCount(Long count) {
        return count != null ? count : 0L;
    }

}
