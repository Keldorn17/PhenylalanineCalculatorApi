package com.keldorn.phenylalaninecalculatorapi;

import com.keldorn.phenylalaninecalculatorapi.constant.ApiResponses;
import com.keldorn.phenylalaninecalculatorapi.dto.error.ErrorResponse;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;
import com.keldorn.phenylalaninecalculatorapi.service.KeycloakAdminClient;
import com.keldorn.phenylalaninecalculatorapi.utils.RestTestUtils;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import java.math.BigDecimal;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.assertj.core.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.mysql.MySQLContainer;

@AutoConfigureRestTestClient
@Import(BaseIntegrationTest.TestSecurityConfig.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class BaseIntegrationTest extends RestTestUtils {

    private static final KeyPair RSA_KEY_PAIR = generateRsaKeyPair();

    @Autowired
    protected RestTestClient restTestClient;

    @MockitoBean
    protected KeycloakAdminClient keycloakAdminClient;

    static final MySQLContainer mysql = new MySQLContainer("mysql:9.6.0")
            .withDatabaseName("phenylalanine")
            .withUsername("test_user")
            .withPassword("test_pass")
            .withTmpFs(Map.of("/var/lib/mysql", "rw"))
            .withCommand(
                    "--innodb-flush-log-at-trx-commit=0",
                    "--innodb-doublewrite=0",
                    "--sync-binlog=0"
            );

    static {
        mysql.start();
    }

    @TestConfiguration
    static class TestSecurityConfig {

        @Bean
        @Primary
        JwtDecoder jwtDecoder() {
            return NimbusJwtDecoder.withPublicKey((RSAPublicKey) RSA_KEY_PAIR.getPublic()).build();
        }

    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.liquibase.enabled", () -> "true");
    }

    protected String getAccessToken() {
        return createAccessToken(TestEntityFactory.DEFAULT_USER_ID,
                TestEntityFactory.DEFAULT_USERNAME,
                TestEntityFactory.DEFAULT_EMAIL);
    }

    protected String createAccessToken(UUID userId, String username, String email) {
        return createAccessToken(userId, username, email, List.of("USER"));
    }

    protected String createAccessToken(UUID userId, String username, String email, List<String> roles) {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(userId.toString())
                .issuer("http://localhost:8081/realms/phe-dev")
                .claim("preferred_username", username)
                .claim("email", email)
                .claim("realm_access", Map.of("roles", roles))
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(300)))
                .build();
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        try {
            signedJWT.sign(new RSASSASigner(RSA_KEY_PAIR.getPrivate()));
        } catch (JOSEException e) {
            throw new IllegalStateException("Failed to sign test JWT", e);
        }
        return signedJWT.serialize();
    }

    private static KeyPair generateRsaKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to generate RSA key pair for tests", e);
        }
    }

    protected static ErrorResponse error(HttpStatus status, String details) {
        return new ErrorResponse(
                ApiResponses.CLIENT_ERROR,
                status.getReasonPhrase(),
                details,
                status
        );
    }

    @SuppressWarnings("unchecked")
    protected <T> void verifyResponse(RestTestClient.ResponseSpec spec, T expected) {
        if (expected != null) {
            Class<T> responseClass = (Class<T>) expected.getClass();
            spec.expectBody(responseClass)
                    .value(actual -> Assertions.assertThat(actual).usingRecursiveComparison()
                            .withComparatorForType(Comparator.nullsFirst(BigDecimal::compareTo), BigDecimal.class)
                            .withComparatorForType(Comparator.nullsFirst(ChronoZonedDateTime::compareTo),
                                    ZonedDateTime.class)
                            .isEqualTo(expected));
        }
    }

}
