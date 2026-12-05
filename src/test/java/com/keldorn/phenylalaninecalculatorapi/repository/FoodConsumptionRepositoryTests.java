package com.keldorn.phenylalaninecalculatorapi.repository;

import com.keldorn.phenylalaninecalculatorapi.annotation.MySQLRepositoryTest;
import com.keldorn.phenylalaninecalculatorapi.annotation.RepositoryCleanUp;
import com.keldorn.phenylalaninecalculatorapi.domain.entity.Food;
import com.keldorn.phenylalaninecalculatorapi.domain.entity.FoodConsumption;
import com.keldorn.phenylalaninecalculatorapi.domain.entity.FoodType;
import com.keldorn.phenylalaninecalculatorapi.domain.entity.User;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;
import com.keldorn.phenylalaninecalculatorapi.repository.projection.DailyIntakeProjection;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@RepositoryCleanUp
@MySQLRepositoryTest
class FoodConsumptionRepositoryTests {

    @Autowired
    private FoodConsumptionRepository foodConsumptionRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private FoodTypeRepository foodTypeRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;
    private FoodType foodType;

    @BeforeEach
    void setUp() {
        user = userRepository.save(TestEntityFactory.user());
        foodType = foodTypeRepository.save(TestEntityFactory.foodType());
        Food food = foodRepository.save(TestEntityFactory.food(foodType));
        foodConsumptionRepository.save(TestEntityFactory.foodConsumption(user, food, TestEntityFactory.CONSUMED_AT));
    }

    @Test
    void findAllByUserAndConsumedAtBetween_shouldReturnListOfFoodConsumption() {
        Pageable pageable = PageRequest.of(0, 20);
        List<FoodConsumption> foodConsumptionResult = foodConsumptionRepository
                .findAllByUserAndConsumedAtBetween(user.getUserId(),
                        TestEntityFactory.START, TestEntityFactory.END, pageable).getContent();
        Assertions.assertThat(foodConsumptionResult).isNotEmpty();
        Assertions.assertThat(foodConsumptionResult)
                .hasSize(1)
                .extracting(FoodConsumption::getFood)
                .extracting(Food::getName)
                .containsExactly(TestEntityFactory.DEFAULT_FOOD_NAME);
    }

    @Test
    void findAllByUserAndConsumedAtBetween_shouldReturnListOfFoodConsumption_whenInvalidUser() {
        Pageable pageable = PageRequest.of(0, 20);
        List<FoodConsumption> foodConsumptionResult = foodConsumptionRepository
                .findAllByUserAndConsumedAtBetween(UUID.randomUUID(),
                        TestEntityFactory.START, TestEntityFactory.END, pageable).getContent();
        Assertions.assertThat(foodConsumptionResult).isEmpty();
    }

    @Test
    void findAllByUserAndConsumedAtBetween_shouldReturnListOfFoodConsumption_whenInvalidDateInterval() {
        Pageable pageable = PageRequest.of(0, 20);
        List<FoodConsumption> foodConsumptionResult = foodConsumptionRepository
                .findAllByUserAndConsumedAtBetween(user.getUserId(),
                        TestEntityFactory.END, TestEntityFactory.END.plusSeconds(60L), pageable).getContent();
        Assertions.assertThat(foodConsumptionResult).isEmpty();
    }

    @Test
    void calculateDailyIntake_shouldReturnAggregatedIntakeAndZeroForNullMacros() {
        DailyIntakeProjection result = foodConsumptionRepository.calculateDailyIntake(
                user.getUserId(), TestEntityFactory.START, TestEntityFactory.END);
        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getConsumedPhenylalanine())
                .isEqualByComparingTo(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE);
        Assertions.assertThat(result.getCalories()).isEqualByComparingTo(BigDecimal.ONE);
        Assertions.assertThat(result.getProtein()).isEqualByComparingTo(BigDecimal.ONE);
        Assertions.assertThat(result.getFat()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getSaturatedFat()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getCarbohydrates()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getSugars()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getFiber()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getSalt()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getSodium()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getAspartameEntryCount()).isZero();
        Assertions.assertThat(result.getGelatinEntryCount()).isZero();
    }

    @Test
    void calculateDailyIntake_shouldAggregateMacrosAndIngredientWarningsAcrossMultipleEntries() {
        Food macroFood1 = foodRepository.save(Food.builder()
                .name("macroFood1")
                .protein(new BigDecimal("2.00"))
                .calories(new BigDecimal("100.00"))
                .phenylalanine(new BigDecimal("50.00"))
                .fat(new BigDecimal("4.00"))
                .saturatedFat(new BigDecimal("1.00"))
                .carbohydrates(new BigDecimal("20.00"))
                .sugars(new BigDecimal("10.00"))
                .fiber(new BigDecimal("3.00"))
                .salt(new BigDecimal("0.50"))
                .sodium(new BigDecimal("200.00"))
                .containsAspartame(true)
                .containsGelatin(false)
                .foodType(foodType)
                .build());
        Food macroFood2 = foodRepository.save(Food.builder()
                .name("macroFood2")
                .protein(new BigDecimal("4.00"))
                .calories(new BigDecimal("200.00"))
                .phenylalanine(new BigDecimal("120.00"))
                .fat(new BigDecimal("6.00"))
                .saturatedFat(new BigDecimal("2.00"))
                .carbohydrates(new BigDecimal("30.00"))
                .sugars(new BigDecimal("5.00"))
                .fiber(new BigDecimal("1.00"))
                .salt(new BigDecimal("1.00"))
                .sodium(new BigDecimal("400.00"))
                .containsAspartame(true)
                .containsGelatin(true)
                .foodType(foodType)
                .build());

        foodConsumptionRepository.save(FoodConsumption.builder()
                .user(user)
                .food(macroFood1)
                .amount(new BigDecimal("150.00"))
                .phenylalanineAmount(new BigDecimal("75.0000"))
                .consumedAt(TestEntityFactory.CONSUMED_AT.plusHours(1))
                .build());
        foodConsumptionRepository.save(FoodConsumption.builder()
                .user(user)
                .food(macroFood2)
                .amount(new BigDecimal("50.00"))
                .phenylalanineAmount(new BigDecimal("60.0000"))
                .consumedAt(TestEntityFactory.CONSUMED_AT.plusHours(2))
                .build());

        DailyIntakeProjection result = foodConsumptionRepository.calculateDailyIntake(
                user.getUserId(), TestEntityFactory.START, TestEntityFactory.END);

        Assertions.assertThat(result.getConsumedPhenylalanine()).isEqualByComparingTo(new BigDecimal("145.0000"));
        Assertions.assertThat(result.getCalories()).isEqualByComparingTo(new BigDecimal("251.00"));
        Assertions.assertThat(result.getProtein()).isEqualByComparingTo(new BigDecimal("6.00"));
        Assertions.assertThat(result.getFat()).isEqualByComparingTo(new BigDecimal("9.00"));
        Assertions.assertThat(result.getSaturatedFat()).isEqualByComparingTo(new BigDecimal("2.50"));
        Assertions.assertThat(result.getCarbohydrates()).isEqualByComparingTo(new BigDecimal("45.00"));
        Assertions.assertThat(result.getSugars()).isEqualByComparingTo(new BigDecimal("17.50"));
        Assertions.assertThat(result.getFiber()).isEqualByComparingTo(new BigDecimal("5.00"));
        Assertions.assertThat(result.getSalt()).isEqualByComparingTo(new BigDecimal("1.25"));
        Assertions.assertThat(result.getSodium()).isEqualByComparingTo(new BigDecimal("500.00"));
        Assertions.assertThat(result.getAspartameEntryCount()).isEqualTo(2L);
        Assertions.assertThat(result.getGelatinEntryCount()).isEqualTo(1L);
    }

    @Test
    void calculateDailyIntake_shouldIncludeSoftDeletedFoodInHistoricalIntake() {
        Food deletedFood = foodRepository.save(Food.builder()
                .name("deletedFood")
                .protein(new BigDecimal("5.00"))
                .calories(new BigDecimal("80.00"))
                .phenylalanine(new BigDecimal("25.00"))
                .fat(new BigDecimal("2.00"))
                .containsGelatin(true)
                .isDeleted(true)
                .foodType(foodType)
                .build());
        foodConsumptionRepository.save(FoodConsumption.builder()
                .user(user)
                .food(deletedFood)
                .amount(new BigDecimal("100.00"))
                .phenylalanineAmount(new BigDecimal("25.0000"))
                .consumedAt(TestEntityFactory.END.plusHours(1))
                .build());

        DailyIntakeProjection result = foodConsumptionRepository.calculateDailyIntake(
                user.getUserId(), TestEntityFactory.END, TestEntityFactory.END.plusDays(1));

        Assertions.assertThat(result.getConsumedPhenylalanine()).isEqualByComparingTo(new BigDecimal("25.0000"));
        Assertions.assertThat(result.getCalories()).isEqualByComparingTo(new BigDecimal("80.00"));
        Assertions.assertThat(result.getProtein()).isEqualByComparingTo(new BigDecimal("5.00"));
        Assertions.assertThat(result.getFat()).isEqualByComparingTo(new BigDecimal("2.00"));
        Assertions.assertThat(result.getGelatinEntryCount()).isEqualTo(1L);
    }

    @Test
    void calculateDailyIntake_shouldReturnZeros_whenNoEntriesInRange() {
        DailyIntakeProjection result = foodConsumptionRepository.calculateDailyIntake(
                user.getUserId(), TestEntityFactory.END, TestEntityFactory.END.plusDays(1));
        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getConsumedPhenylalanine()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getCalories()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getProtein()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getFat()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getSaturatedFat()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getCarbohydrates()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getSugars()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getFiber()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getSalt()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getSodium()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(result.getAspartameEntryCount()).isZero();
        Assertions.assertThat(result.getGelatinEntryCount()).isZero();
    }

}
