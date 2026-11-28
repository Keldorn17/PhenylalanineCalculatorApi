package com.keldorn.phenylalaninecalculatorapi.controller;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.keldorn.phenylalaninecalculatorapi.constant.ApiRoutes;
import com.keldorn.phenylalaninecalculatorapi.dto.user.UserRequest;
import com.keldorn.phenylalaninecalculatorapi.dto.user.UserResponse;
import com.keldorn.phenylalaninecalculatorapi.exception.DeletedUserTokenReceivedException;
import com.keldorn.phenylalaninecalculatorapi.exception.InvalidJwtTokenReceivedException;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;
import com.keldorn.phenylalaninecalculatorapi.service.UserService;

import java.math.BigDecimal;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(UserController.class)
class UserControllerTests {

    @MockitoBean
    private UserService userService;

    @Autowired
    private RestTestClient restTestClient;

    @Test
    void me_shouldReturn200() {
        UserResponse expectedResponse = TestEntityFactory.userResponse();
        when(userService.getProfile()).thenReturn(expectedResponse);
        UserResponse response = restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserResponse.class)
                .returnResult()
                .getResponseBody();
        doAssertionsCheckOnResponse(response, expectedResponse);
    }

    @Test
    void me_shouldReturn401_whenUserUnauthorized() {
        when(userService.getProfile()).thenThrow(InvalidJwtTokenReceivedException.class);
        restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void me_shouldReturn401_whenZombieUser() {
        when(userService.getProfile()).thenThrow(DeletedUserTokenReceivedException.class);
        restTestClient.get()
                .uri(ApiRoutes.USER_PATH)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void updateUser_shouldReturn200() {
        UserResponse expectedResponse = TestEntityFactory.userResponse();
        UserRequest request = new UserRequest(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE);
        when(userService.update(request)).thenReturn(expectedResponse);
        UserResponse response = restTestClient.patch()
                .uri(ApiRoutes.USER_PATH)
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserResponse.class)
                .returnResult()
                .getResponseBody();
        doAssertionsCheckOnResponse(response, expectedResponse);
    }

    @Test
    void updateUser_shouldReturn400_whenDailyLimitIsNegative() {
        UserRequest request = new UserRequest(BigDecimal.valueOf(-1));
        restTestClient.patch()
                .uri(ApiRoutes.USER_PATH)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void updateUser_shouldReturn401_whenUserUnauthorized() {
        UserRequest request = new UserRequest(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE);
        when(userService.update(request)).thenThrow(InvalidJwtTokenReceivedException.class);
        restTestClient.patch()
                .uri(ApiRoutes.USER_PATH)
                .body(request)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void updateUser_shouldReturn401_whenZombieUser() {
        UserRequest request = new UserRequest(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE);
        when(userService.update(request)).thenThrow(DeletedUserTokenReceivedException.class);
        restTestClient.patch()
                .uri(ApiRoutes.USER_PATH)
                .body(request)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void deleteUser_shouldReturn204() {
        restTestClient.delete()
                .uri(ApiRoutes.USER_PATH)
                .exchange()
                .expectStatus().isNoContent();
        verify(userService).delete();
    }

    @Test
    void deleteUser_shouldReturn401_whenUserUnauthorized() {
        doThrow(InvalidJwtTokenReceivedException.class).when(userService).delete();
        restTestClient.delete()
                .uri(ApiRoutes.USER_PATH)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void deleteUser_shouldReturn401_whenZombieUser() {
        doThrow(DeletedUserTokenReceivedException.class).when(userService).delete();
        restTestClient.delete()
                .uri(ApiRoutes.USER_PATH)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    private void doAssertionsCheckOnResponse(UserResponse response, UserResponse expectedResponse) {
        Assertions.assertThat(response).isNotNull();
        Assertions.assertThat(response.id()).isEqualTo(expectedResponse.id());
        Assertions.assertThat(response.email()).isEqualTo(expectedResponse.email());
        Assertions.assertThat(response.username()).isEqualTo(expectedResponse.username());
        Assertions.assertThat(response.dailyLimit()).isEqualByComparingTo(expectedResponse.dailyLimit());
    }

}
