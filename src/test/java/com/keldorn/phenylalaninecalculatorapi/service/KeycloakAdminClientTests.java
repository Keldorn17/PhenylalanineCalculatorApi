package com.keldorn.phenylalaninecalculatorapi.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.keldorn.phenylalaninecalculatorapi.config.KeycloakProperties;
import com.keldorn.phenylalaninecalculatorapi.exception.KeycloakAdminException;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class KeycloakAdminClientTests {

    private static final String SERVER_URL = "http://localhost:8081";
    private static final String REALM = "phe-dev";

    private MockRestServiceServer mockServer;
    private KeycloakAdminClient keycloakAdminClient;

    @BeforeEach
    void setUp() {
        KeycloakProperties properties = new KeycloakProperties();
        properties.setServerUrl(SERVER_URL);
        properties.setRealm(REALM);
        properties.setAdminClientId("phe-api");
        properties.setAdminClientSecret("dummy-secret");

        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        keycloakAdminClient = new KeycloakAdminClient(builder, properties);
    }

    @Test
    void deleteUser_shouldFetchClientCredentialsTokenAndDeleteUser() {
        UUID userId = TestEntityFactory.DEFAULT_USER_ID;

        mockServer.expect(requestTo(SERVER_URL + "/realms/" + REALM + "/protocol/openid-connect/token"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andRespond(withSuccess("{\"access_token\":\"admin-jwt\"}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(SERVER_URL + "/admin/realms/" + REALM + "/users/" + userId))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer admin-jwt"))
                .andRespond(withNoContent());

        keycloakAdminClient.deleteUser(userId);
        mockServer.verify();
    }

    @Test
    void deleteUser_shouldSucceedIdempotently_whenUserAlreadyDeletedInKeycloak() {
        UUID userId = TestEntityFactory.DEFAULT_USER_ID;

        mockServer.expect(requestTo(SERVER_URL + "/realms/" + REALM + "/protocol/openid-connect/token"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"access_token\":\"admin-jwt\"}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(SERVER_URL + "/admin/realms/" + REALM + "/users/" + userId))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withResourceNotFound());

        keycloakAdminClient.deleteUser(userId);
        mockServer.verify();
    }

    @Test
    void deleteUser_shouldThrowKeycloakAdminException_whenKeycloakReturnsError() {
        UUID userId = TestEntityFactory.DEFAULT_USER_ID;

        mockServer.expect(requestTo(SERVER_URL + "/realms/" + REALM + "/protocol/openid-connect/token"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"access_token\":\"admin-jwt\"}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(SERVER_URL + "/admin/realms/" + REALM + "/users/" + userId))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withServerError());

        assertThatThrownBy(() -> keycloakAdminClient.deleteUser(userId))
                .isInstanceOf(KeycloakAdminException.class);
        mockServer.verify();
    }

}
