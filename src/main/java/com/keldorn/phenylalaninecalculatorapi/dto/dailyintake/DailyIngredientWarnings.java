package com.keldorn.phenylalaninecalculatorapi.dto.dailyintake;

import lombok.Builder;

import io.swagger.v3.oas.annotations.media.Schema;

@Builder
public record DailyIngredientWarnings(
        @Schema(description = "Indicates whether any food consumed on this day contains aspartame")
        boolean containsAspartame,
        @Schema(description = "Number of consumption entries containing aspartame on this day")
        long aspartameEntryCount,
        @Schema(description = "Indicates whether any food consumed on this day contains gelatin")
        boolean containsGelatin,
        @Schema(description = "Number of consumption entries containing gelatin on this day")
        long gelatinEntryCount
) {

    public static DailyIngredientWarnings none() {
        return new DailyIngredientWarnings(false, 0L, false, 0L);
    }

}
