package com.keldorn.phenylalaninecalculatorapi.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.keldorn.phenylalaninecalculatorapi.dto.dailyintake.DailyIntakeResponse;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;
import com.keldorn.phenylalaninecalculatorapi.repository.FoodConsumptionRepository;
import com.keldorn.phenylalaninecalculatorapi.repository.projection.DailyIntakeProjection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.UUID;
import java.util.stream.Stream;

import lombok.Builder;
import lombok.Getter;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

@ExtendWith(MockitoExtension.class)
class DailyIntakeServiceTests {

    @Mock
    private FoodConsumptionRepository foodConsumptionRepository;

    @Mock
    private UserService userService;

    @Mock
    private ObjectProvider<DailyIntakeService> selfProvider;

    @InjectMocks
    private DailyIntakeService dailyIntakeService;

    @BeforeEach
    void setUp() {
        lenient().when(selfProvider.getObject()).thenReturn(dailyIntakeService);
    }

    private final UUID userId = TestEntityFactory.DEFAULT_USER_ID;

    @Test
    void findByDate_shouldReturnsDailyIntakeResponse_whenFoodConsumptionExists() {
        DailyIntakeProjection projection = TestDailyIntakeProjection.builder()
                .consumedPhenylalanine(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                .calories(new BigDecimal("114.0000"))
                .protein(new BigDecimal("10.5200"))
                .fat(new BigDecimal("2.7550"))
                .saturatedFat(new BigDecimal("0.7950"))
                .carbohydrates(new BigDecimal("50.7150"))
                .sugars(new BigDecimal("30.5850"))
                .fiber(new BigDecimal("5.6000"))
                .salt(new BigDecimal("0.2500"))
                .sodium(new BigDecimal("101.5000"))
                .aspartameEntryCount(2L)
                .gelatinEntryCount(1L)
                .build();
        when(userService.getCurrentUserId()).thenReturn(userId);
        when(userService.getCurrentUserDailyLimit()).thenReturn(BigDecimal.valueOf(400));
        when(foodConsumptionRepository.calculateDailyIntake(eq(userId), any(ZonedDateTime.class),
                any(ZonedDateTime.class)))
                .thenReturn(projection);

        DailyIntakeResponse response = dailyIntakeService.findByDate(TestEntityFactory.TEST_DATE);

        Assertions.assertThat(response.date()).isEqualTo(TestEntityFactory.TEST_DATE);
        Assertions.assertThat(response.consumedPhenylalanine()).isEqualByComparingTo(
                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE);
        Assertions.assertThat(response.dailyLimit()).isEqualByComparingTo(BigDecimal.valueOf(400));
        Assertions.assertThat(response.nutrition().calories()).isEqualTo(new BigDecimal("114.00"));
        Assertions.assertThat(response.nutrition().protein()).isEqualTo(new BigDecimal("10.52"));
        Assertions.assertThat(response.nutrition().fat()).isEqualTo(new BigDecimal("2.76"));
        Assertions.assertThat(response.nutrition().saturatedFat()).isEqualTo(new BigDecimal("0.80"));
        Assertions.assertThat(response.nutrition().carbohydrates()).isEqualTo(new BigDecimal("50.72"));
        Assertions.assertThat(response.nutrition().sugars()).isEqualTo(new BigDecimal("30.59"));
        Assertions.assertThat(response.nutrition().fiber()).isEqualTo(new BigDecimal("5.60"));
        Assertions.assertThat(response.nutrition().salt()).isEqualTo(new BigDecimal("0.25"));
        Assertions.assertThat(response.nutrition().sodium()).isEqualTo(new BigDecimal("101.50"));
        Assertions.assertThat(response.warnings().containsAspartame()).isTrue();
        Assertions.assertThat(response.warnings().aspartameEntryCount()).isEqualTo(2L);
        Assertions.assertThat(response.warnings().containsGelatin()).isTrue();
        Assertions.assertThat(response.warnings().gelatinEntryCount()).isEqualTo(1L);
    }

    @Test
    void findByDate_shouldHandleNullProjectionGracefully() {
        when(userService.getCurrentUserId()).thenReturn(userId);
        when(userService.getCurrentUserDailyLimit()).thenReturn(BigDecimal.valueOf(300));
        when(foodConsumptionRepository.calculateDailyIntake(eq(userId), any(ZonedDateTime.class),
                any(ZonedDateTime.class)))
                .thenReturn(null);

        DailyIntakeResponse response = dailyIntakeService.findByDate(TestEntityFactory.TEST_DATE);

        Assertions.assertThat(response.date()).isEqualTo(TestEntityFactory.TEST_DATE);
        Assertions.assertThat(response.consumedPhenylalanine()).isEqualByComparingTo(BigDecimal.ZERO);
        Assertions.assertThat(response.dailyLimit()).isEqualByComparingTo(BigDecimal.valueOf(300));
        Assertions.assertThat(response.nutrition().calories()).isEqualTo(new BigDecimal("0.00"));
        Assertions.assertThat(response.warnings().containsAspartame()).isFalse();
        Assertions.assertThat(response.warnings().aspartameEntryCount()).isZero();
        Assertions.assertThat(response.warnings().containsGelatin()).isFalse();
        Assertions.assertThat(response.warnings().gelatinEntryCount()).isZero();
    }

    @Test
    void findByDate_withZonedDateTime_shouldReturnDailyIntakeResponse() {
        DailyIntakeProjection projection = TestDailyIntakeProjection.builder()
                .consumedPhenylalanine(BigDecimal.valueOf(15))
                .aspartameEntryCount(0L)
                .gelatinEntryCount(0L)
                .build();
        when(userService.getCurrentUserId()).thenReturn(userId);
        when(foodConsumptionRepository.calculateDailyIntake(eq(userId), any(ZonedDateTime.class),
                any(ZonedDateTime.class)))
                .thenReturn(projection);

        DailyIntakeResponse response = dailyIntakeService.findByDate(TestEntityFactory.TEST_ZONED_DATE_TIME);

        Assertions.assertThat(response.date()).isEqualTo(TestEntityFactory.TEST_DATE);
        Assertions.assertThat(response.consumedPhenylalanine()).isEqualByComparingTo(BigDecimal.valueOf(15));
        Assertions.assertThat(response.nutrition().calories()).isEqualTo(new BigDecimal("0.00"));
        Assertions.assertThat(response.warnings().containsAspartame()).isFalse();
        Assertions.assertThat(response.warnings().containsGelatin()).isFalse();
    }

    @ParameterizedTest(name = "{index} - {0}")
    @MethodSource("timezoneDayBoundaryTestCases")
    void findByDate_withTimezone_shouldQueryExpectedUtcDayBounds(String scenario,
            LocalDate localDate,
            String timezone,
            ZonedDateTime expectedStartUtc,
            ZonedDateTime expectedEndUtc) {
        when(userService.getCurrentUserId()).thenReturn(userId);
        ArgumentCaptor<ZonedDateTime> startCaptor = ArgumentCaptor.forClass(ZonedDateTime.class);
        ArgumentCaptor<ZonedDateTime> endCaptor = ArgumentCaptor.forClass(ZonedDateTime.class);
        when(foodConsumptionRepository.calculateDailyIntake(eq(userId), startCaptor.capture(), endCaptor.capture()))
                .thenReturn(TestDailyIntakeProjection.builder().consumedPhenylalanine(BigDecimal.TEN).build());
        DailyIntakeResponse response = dailyIntakeService.findByDate(localDate.atStartOfDay(ZoneOffset.UTC), timezone);
        Assertions.assertThat(response.date()).isEqualTo(localDate);
        Assertions.assertThat(startCaptor.getValue().toInstant()).isEqualTo(expectedStartUtc.toInstant());
        Assertions.assertThat(endCaptor.getValue().toInstant()).isEqualTo(expectedEndUtc.toInstant());
    }

    private static Stream<Arguments> timezoneDayBoundaryTestCases() {
        return Stream.of(
                Arguments.of("Winter CET (UTC+1)",
                        LocalDate.of(2026, 11, 20),
                        "Europe/Budapest",
                        ZonedDateTime.parse("2026-11-19T23:00:00Z"),
                        ZonedDateTime.parse("2026-11-20T23:00:00Z")),
                Arguments.of("Summer CEST (UTC+2)",
                        LocalDate.of(2026, 7, 20),
                        "Europe/Budapest",
                        ZonedDateTime.parse("2026-07-19T22:00:00Z"),
                        ZonedDateTime.parse("2026-07-20T22:00:00Z")),
                Arguments.of("DST spring forward (23-hour day)",
                        LocalDate.of(2026, 3, 29),
                        "Europe/Budapest",
                        ZonedDateTime.parse("2026-03-28T23:00:00Z"),
                        ZonedDateTime.parse("2026-03-29T22:00:00Z")),
                Arguments.of("DST fall back (25-hour day)",
                        LocalDate.of(2026, 10, 25),
                        "Europe/Budapest",
                        ZonedDateTime.parse("2026-10-24T22:00:00Z"),
                        ZonedDateTime.parse("2026-10-25T23:00:00Z"))
        );
    }

    @Getter
    @Builder
    private static class TestDailyIntakeProjection implements DailyIntakeProjection {

        private BigDecimal consumedPhenylalanine;
        private BigDecimal calories;
        private BigDecimal protein;
        private BigDecimal fat;
        private BigDecimal saturatedFat;
        private BigDecimal carbohydrates;
        private BigDecimal sugars;
        private BigDecimal fiber;
        private BigDecimal salt;
        private BigDecimal sodium;
        private Long aspartameEntryCount;
        private Long gelatinEntryCount;

    }

}
