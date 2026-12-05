package com.keldorn.phenylalaninecalculatorapi.controller;

import com.keldorn.phenylalaninecalculatorapi.BaseIntegrationTest;
import com.keldorn.phenylalaninecalculatorapi.constant.ApiRoutes;

import java.time.LocalDate;
import java.time.Month;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;

class DailyIntakeControllerIT extends BaseIntegrationTest {

    private static final LocalDate REGISTERED_DATE = LocalDate.of(2026, Month.JANUARY, 1);
    private static final LocalDate MULTI_ENTRY_DATE = LocalDate.of(2026, Month.FEBRUARY, 15);
    private static final LocalDate SOFT_DELETED_FOOD_DATE = LocalDate.of(2026, Month.MARCH, 10);
    private static final LocalDate UNREGISTERED_DATE = LocalDate.of(2026, Month.APRIL, 3);
    private static final String MALFORMED_DATE = "malformed date";

    @MethodSource("getDailyIntakeTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testGetDailyIntake(String description,
            String date,
            HttpStatus expectedStatus,
            String expectedResponsePath) {
        String token = getAccessToken();
        restTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ApiRoutes.DAILY_INTAKE_PATH)
                        .queryParam("date", date)
                        .build()
                )
                .headers(withBearer(token))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody(String.class)
                .value(response -> assertJson(expectedResponsePath, response));
    }

    @Test
    void testGetDailyIntake_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        restTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ApiRoutes.DAILY_INTAKE_PATH)
                        .queryParam("date", REGISTERED_DATE)
                        .build()
                )
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(String.class)
                .value(response -> assertJson("daily_intake/response/get_daily_intake_unauthorized.json", response));
    }

    private static Stream<Arguments> getDailyIntakeTestCases() {
        return Stream.of(
                Arguments.of("Successful daily intake retrieval",
                        REGISTERED_DATE.toString(),
                        HttpStatus.OK,
                        "daily_intake/response/get_daily_intake.json"
                ),
                Arguments.of("Successful daily intake retrieval with aggregated macros and ingredient warnings",
                        MULTI_ENTRY_DATE.toString(),
                        HttpStatus.OK,
                        "daily_intake/response/get_daily_intake_with_macros_and_warnings.json"
                ),
                Arguments.of("Successful daily intake retrieval including soft-deleted food",
                        SOFT_DELETED_FOOD_DATE.toString(),
                        HttpStatus.OK,
                        "daily_intake/response/get_daily_intake_soft_deleted_food.json"
                ),
                Arguments.of("Not found for specified day",
                        UNREGISTERED_DATE.toString(),
                        HttpStatus.OK,
                        "daily_intake/response/get_daily_intake_empty_day.json"
                ),
                Arguments.of("Malformed Date received",
                        MALFORMED_DATE,
                        HttpStatus.BAD_REQUEST,
                        "daily_intake/response/get_daily_intake_malformed_date.json"
                ),
                Arguments.of("Missing Date parameter",
                        null,
                        HttpStatus.BAD_REQUEST,
                        "daily_intake/response/get_daily_intake_missing_date.json"
                )
        );
    }

}
