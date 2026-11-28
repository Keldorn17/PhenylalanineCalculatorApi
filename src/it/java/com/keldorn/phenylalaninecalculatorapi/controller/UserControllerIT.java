package com.keldorn.phenylalaninecalculatorapi.controller;

import static org.mockito.Mockito.verify;

import com.keldorn.phenylalaninecalculatorapi.BaseIntegrationTest;
import com.keldorn.phenylalaninecalculatorapi.annotation.DirtyTest;
import com.keldorn.phenylalaninecalculatorapi.constant.ApiResponses;
import com.keldorn.phenylalaninecalculatorapi.constant.ApiRoutes;
import com.keldorn.phenylalaninecalculatorapi.dto.error.ErrorResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.user.UserRequest;
import com.keldorn.phenylalaninecalculatorapi.dto.user.UserResponse;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;

class UserControllerIT extends BaseIntegrationTest {

    private static final BigDecimal UPDATED_DAILY_LIMIT = BigDecimal.TEN.setScale(2, RoundingMode.HALF_UP);

    @Test
    void testMe_shouldReturn200() {
        UserResponse expectedResponse = userResponse();
        var responseSpec = restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isOk();
        verifyResponse(responseSpec, expectedResponse);
    }

    @Test
    void testMe_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        ErrorResponse expectedResponse = error(HttpStatus.UNAUTHORIZED, ApiResponses.AUTHENTICATION_REQUIRED_RESPONSE);
        var responseSpec = restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .exchange()
                .expectStatus().isUnauthorized();
        verifyResponse(responseSpec, expectedResponse);
    }

    @Test
    void testMe_shouldReturn401FromSecurityLayer_whenTokenIsInvalid() {
        ErrorResponse expectedResponse = error(HttpStatus.UNAUTHORIZED, ApiResponses.UNAUTHORIZED_RESPONSE);
        var responseSpec = restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .headers(withBearer("not-a-valid-jwt"))
                .exchange()
                .expectStatus().isUnauthorized();
        verifyResponse(responseSpec, expectedResponse);
    }

    @Test
    void testMe_shouldReturn200AndDailyLimitNull() {
        UserResponse expectedResponse = new UserResponse(
                TestEntityFactory.SECOND_USER_ID,
                TestEntityFactory.SECOND_USERNAME,
                TestEntityFactory.SECOND_EMAIL,
                null
        );
        String token = createAccessToken(
                TestEntityFactory.SECOND_USER_ID,
                TestEntityFactory.SECOND_USERNAME,
                TestEntityFactory.SECOND_EMAIL
        );
        var responseSpec = restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .headers(withBearer(token))
                .exchange()
                .expectStatus().isOk();
        verifyResponse(responseSpec, expectedResponse);
    }

    @Test
    @DirtyTest
    void testMe_shouldJitProvisionNewKeycloakUser() {
        UUID freshUserId = UUID.randomUUID();
        String freshUsername = "jitUser";
        String freshEmail = "jit@testmail.com";
        String token = createAccessToken(freshUserId, freshUsername, freshEmail);
        UserResponse expectedResponse = new UserResponse(freshUserId, freshUsername, freshEmail, null);
        var responseSpec = restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .headers(withBearer(token))
                .exchange()
                .expectStatus().isOk();
        verifyResponse(responseSpec, expectedResponse);
    }

    @DirtyTest
    @ParameterizedTest(name = "{index} - {0}")
    @MethodSource("updateUserTestCases")
    void testUpdateUser(String description,
            UserRequest request,
            HttpStatus expectedStatus,
            Object expectedResponse) {
        var responseSpec = restTestClient.patch()
                .uri(ApiRoutes.USER_PATH)
                .body(request)
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus);
        if (expectedStatus.is2xxSuccessful()) {
            verifyResponse(responseSpec, (UserResponse) expectedResponse);
            return;
        }
        verifyResponse(responseSpec, (ErrorResponse) expectedResponse);
    }

    @Test
    void testUpdateUser_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        UserRequest request = new UserRequest(UPDATED_DAILY_LIMIT);
        ErrorResponse expectedResponse = error(HttpStatus.UNAUTHORIZED, ApiResponses.AUTHENTICATION_REQUIRED_RESPONSE);
        var responseSpec = restTestClient.patch()
                .uri(ApiRoutes.USER_PATH)
                .body(request)
                .exchange()
                .expectStatus().isUnauthorized();
        verifyResponse(responseSpec, expectedResponse);
    }

    @Test
    @DirtyTest
    void testDelete_shouldReturn204AndRevokeSubsequentRequests() {
        UUID freshUserId = UUID.randomUUID();
        String token = createAccessToken(freshUserId, "deleteUser", "delete_user@mail.com");
        restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .headers(withBearer(token))
                .exchange()
                .expectStatus().isOk();
        restTestClient.delete()
                .uri(ApiRoutes.USER_PATH)
                .headers(withBearer(token))
                .exchange()
                .expectStatus().isNoContent();
        verify(keycloakAdminClient).deleteUser(freshUserId);
        ErrorResponse expectedRevokedResponse = error(HttpStatus.UNAUTHORIZED, ApiResponses.DELETED_ACCOUNT_RESPONSE);
        var revokedSpec = restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .headers(withBearer(token))
                .exchange()
                .expectStatus().isUnauthorized();
        verifyResponse(revokedSpec, expectedRevokedResponse);
    }

    private static Stream<Arguments> updateUserTestCases() {
        return Stream.of(
                Arguments.of("Successful dailyLimit update",
                        new UserRequest(UPDATED_DAILY_LIMIT),
                        HttpStatus.OK,
                        userResponse(UPDATED_DAILY_LIMIT)
                ),
                Arguments.of("Keep existing dailyLimit when null passed",
                        new UserRequest(null),
                        HttpStatus.OK,
                        userResponse()
                ),
                Arguments.of("Negative dailyLimit passed",
                        new UserRequest(BigDecimal.valueOf(-1)),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, "dailyLimit: must be greater than or equal to 0")
                )
        );
    }

    private static UserResponse userResponse(BigDecimal dailyLimit) {
        return new UserResponse(TestEntityFactory.DEFAULT_USER_ID,
                TestEntityFactory.DEFAULT_USERNAME,
                TestEntityFactory.DEFAULT_EMAIL,
                dailyLimit);
    }

    private static UserResponse userResponse() {
        return userResponse(BigDecimal.valueOf(400L).setScale(2, RoundingMode.HALF_UP));
    }

}
