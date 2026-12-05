package com.keldorn.phenylalaninecalculatorapi.repository.projection;

import java.math.BigDecimal;

public interface DailyIntakeProjection {

    BigDecimal getConsumedPhenylalanine();

    BigDecimal getCalories();

    BigDecimal getProtein();

    BigDecimal getFat();

    BigDecimal getSaturatedFat();

    BigDecimal getCarbohydrates();

    BigDecimal getSugars();

    BigDecimal getFiber();

    BigDecimal getSalt();

    BigDecimal getSodium();

    Long getAspartameEntryCount();

    Long getGelatinEntryCount();

}
