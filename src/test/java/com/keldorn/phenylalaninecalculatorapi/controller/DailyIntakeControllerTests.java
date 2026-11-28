package com.keldorn.phenylalaninecalculatorapi.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

import com.keldorn.phenylalaninecalculatorapi.constant.ApiRoutes;
import com.keldorn.phenylalaninecalculatorapi.dto.dailyintake.DailyIntakeResponse;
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
        DailyIntakeResponse expectedResponse = new DailyIntakeResponse(TestEntityFactory.TEST_DATE, BigDecimal.TEN, null);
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
    }

    @Test
    void getDailyIntake_shouldForwardTimezoneQueryParam() {
        String timezone = "Europe/Budapest";
        DailyIntakeResponse expectedResponse = new DailyIntakeResponse(TestEntityFactory.TEST_DATE, BigDecimal.TEN, null);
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
