package com.keldorn.phenylalaninecalculatorapi.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

import com.keldorn.phenylalaninecalculatorapi.constant.ApiRoutes;
import com.keldorn.phenylalaninecalculatorapi.dto.dailyintake.DailyIngredientWarnings;
import com.keldorn.phenylalaninecalculatorapi.dto.dailyintake.DailyIntakeResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.dailyintake.DailyNutritionSummary;
import com.keldorn.phenylalaninecalculatorapi.exception.ResourceNotFoundException;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;
import com.keldorn.phenylalaninecalculatorapi.service.DailyIntakeService;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@WebMvcTest(DailyIntakeController.class)
@AutoConfigureMockMvc(addFilters = false)
class DailyIntakeControllerTests {

    @MockitoBean
    private DailyIntakeService dailyIntakeService;

    @Autowired
    private RestTestClient restTestClient;

    @Test
    void getDailyIntake_shouldReturn200AndDailyIntake() {
        DailyNutritionSummary nutrition = DailyNutritionSummary.builder()
                .calories(new BigDecimal("150.00"))
                .protein(new BigDecimal("5.50"))
                .fat(new BigDecimal("3.25"))
                .saturatedFat(new BigDecimal("1.00"))
                .carbohydrates(new BigDecimal("25.00"))
                .sugars(new BigDecimal("12.00"))
                .fiber(new BigDecimal("4.00"))
                .salt(new BigDecimal("0.30"))
                .sodium(new BigDecimal("120.00"))
                .build();
        DailyIngredientWarnings warnings = new DailyIngredientWarnings(true, 1L, false, 0L);
        DailyIntakeResponse expectedResponse = new DailyIntakeResponse(
                TestEntityFactory.TEST_DATE, BigDecimal.TEN, BigDecimal.valueOf(400), nutrition, warnings);
        when(dailyIntakeService.findByDate(any(ZonedDateTime.class), isNull())).thenReturn(expectedResponse);
        DailyIntakeResponse response = restTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ApiRoutes.DAILY_INTAKE_PATH)
                        .queryParam("date", TestEntityFactory.TEST_DATE)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(DailyIntakeResponse.class)
                .returnResult()
                .getResponseBody();
        Assertions.assertThat(response).isNotNull();
        Assertions.assertThat(response.date()).isEqualTo(expectedResponse.date());
        Assertions.assertThat(response.consumedPhenylalanine()).isEqualByComparingTo(
                expectedResponse.consumedPhenylalanine());
        Assertions.assertThat(response.dailyLimit()).isEqualByComparingTo(expectedResponse.dailyLimit());
        Assertions.assertThat(response.nutrition()).isEqualTo(nutrition);
        Assertions.assertThat(response.warnings()).isEqualTo(warnings);
    }

    @Test
    void getDailyIntake_shouldForwardTimezoneQueryParam() {
        String timezone = "Europe/Budapest";
        DailyIntakeResponse expectedResponse = DailyIntakeResponse.builder()
                .date(TestEntityFactory.TEST_DATE)
                .consumedPhenylalanine(BigDecimal.TEN)
                .nutrition(DailyNutritionSummary.empty())
                .warnings(DailyIngredientWarnings.none())
                .build();
        when(dailyIntakeService.findByDate(any(ZonedDateTime.class), eq(timezone))).thenReturn(expectedResponse);
        DailyIntakeResponse response = restTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ApiRoutes.DAILY_INTAKE_PATH)
                        .queryParam("date", TestEntityFactory.TEST_DATE)
                        .queryParam("timezone", timezone)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(DailyIntakeResponse.class)
                .returnResult()
                .getResponseBody();
        Assertions.assertThat(response).isNotNull();
        Assertions.assertThat(response.date()).isEqualTo(expectedResponse.date());
        Assertions.assertThat(response.consumedPhenylalanine()).isEqualByComparingTo(
                expectedResponse.consumedPhenylalanine());
    }

    @Test
    void getDailyIntake_shouldReturn400_whenDateIsMalformed() {
        restTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ApiRoutes.DAILY_INTAKE_PATH)
                        .queryParam("date", "invalid")
                        .build())
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void getDailyIntake_shouldReturn404_whenResourceNotFound() {
        when(dailyIntakeService.findByDate(any(ZonedDateTime.class), isNull()))
                .thenThrow(ResourceNotFoundException.class);
        restTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ApiRoutes.DAILY_INTAKE_PATH)
                        .queryParam("date", TestEntityFactory.TEST_DATE)
                        .build())
                .exchange()
                .expectStatus().isNotFound();
    }

}
