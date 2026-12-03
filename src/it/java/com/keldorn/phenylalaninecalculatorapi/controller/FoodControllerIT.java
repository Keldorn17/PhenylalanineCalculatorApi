package com.keldorn.phenylalaninecalculatorapi.controller;

import com.keldorn.phenylalaninecalculatorapi.BaseIntegrationTest;
import com.keldorn.phenylalaninecalculatorapi.annotation.DirtyTest;
import com.keldorn.phenylalaninecalculatorapi.constant.ApiResponses;
import com.keldorn.phenylalaninecalculatorapi.constant.ApiRoutes;
import com.keldorn.phenylalaninecalculatorapi.dto.error.ErrorResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.food.FoodRequest;
import com.keldorn.phenylalaninecalculatorapi.dto.food.FoodResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.food.PagedFoodResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.page.PageResponse;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;

class FoodControllerIT extends BaseIntegrationTest {

    private static final Long PRIVATE_FOOD_ID = 5L;
    private static final Long UNKNOWN_ID = 99L;
    private static final Long UPDATE_FOOD_TYPE_ID = 2L;
    private static final String UPDATE_NAME = "updateName";
    private static final Long NEXT_AVAILABLE_FOOD_TYPE_ID = 6L;
    private static final Long NEXT_NEXT_AVAILABLE_FOOD_TYPE_ID = 6L;
    private static final BigDecimal UPDATE_BIGDECIMAL = BigDecimal.ONE;

    @MethodSource("getByIdTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testGetById(String description,
            Long foodId,
            HttpStatus expectedStatus,
            Object expectedResponse) {
        var responseSpec = restTestClient.get()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, foodId))
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus);
        if (expectedStatus.is2xxSuccessful()) {
            verifyResponse(responseSpec, (FoodResponse) expectedResponse);
            return;
        }
        verifyResponse(responseSpec, (ErrorResponse) expectedResponse);
    }

    @Test
    void testGetById_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        ErrorResponse expectedResponse = error(HttpStatus.UNAUTHORIZED, ApiResponses.AUTHENTICATION_REQUIRED_RESPONSE);
        var responseSpec = restTestClient.get()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, TestEntityFactory.DEFAULT_ID))
                .exchange()
                .expectStatus().isUnauthorized();
        verifyResponse(responseSpec, expectedResponse);
    }

    @MethodSource("getAllTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testGetAll(String description,
            Integer pageNumber,
            Integer pageSize,
            String query,
            String sort,
            HttpStatus expectedStatus,
            Object expectedResponse) {
        var responseSpec = restTestClient.get()
                .uri(path(ApiRoutes.FOOD_PATH, pageNumber, pageSize, sort, query))
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus);
        if (expectedStatus.is2xxSuccessful()) {
            verifyResponse(responseSpec, (PagedFoodResponse) expectedResponse);
            return;
        }
        verifyResponse(responseSpec, (ErrorResponse) expectedResponse);
    }

    @Test
    @DirtyTest
    void testGetAll_shouldMatchNameOrFoodTypeName_whenFoodTypeIsNull() {
        String accessToken = getAccessToken();
        String foodName = "NoTypeTestFood";
        FoodRequest createRequest = new FoodRequest(foodName,
                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                null);
        restTestClient.post()
                .uri(ApiRoutes.FOOD_PATH)
                .body(createRequest)
                .headers(withBearer(accessToken))
                .exchange()
                .expectStatus().isCreated();
        String query = "name=ilike='%s' or foodTypeName=ilike='%s'".formatted(foodName, foodName);
        var responseSpec = restTestClient.get()
                .uri(path(ApiRoutes.FOOD_PATH, null, null, null, query))
                .headers(withBearer(accessToken))
                .exchange()
                .expectStatus().isOk();
        PagedFoodResponse expected = new PagedFoodResponse(
                List.of(new FoodResponse(NEXT_AVAILABLE_FOOD_TYPE_ID,
                        foodName,
                        TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                        TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                        TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                        null,
                        null,
                        true,
                        false)),
                new PageResponse(20, 0, 1, 1));
        verifyResponse(responseSpec, expected);
    }

    @DirtyTest
    @MethodSource("postFoodTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testPostFood(String description,
            FoodRequest request,
            HttpStatus expectedStatus,
            Object expectedResponse) {
        var responseSpec = restTestClient.post()
                .uri(ApiRoutes.FOOD_PATH)
                .body(request)
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus);
        if (expectedStatus.is2xxSuccessful()) {
            verifyResponse(responseSpec, (FoodResponse) expectedResponse);
            responseSpec.expectHeader().location(String.valueOf(path(ApiRoutes.FOOD_PATH_BY_ID,
                    NEXT_AVAILABLE_FOOD_TYPE_ID)));
            return;
        }
        verifyResponse(responseSpec, (ErrorResponse) expectedResponse);
    }

    @Test
    @DirtyTest
    void testPostFood_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        FoodRequest request = new FoodRequest(TestEntityFactory.DEFAULT_FOOD_NAME,
                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                null,
                TestEntityFactory.DEFAULT_ID);
        ErrorResponse expectedResponse = error(HttpStatus.UNAUTHORIZED, ApiResponses.AUTHENTICATION_REQUIRED_RESPONSE);
        var responseSpec = restTestClient.post()
                .uri(ApiRoutes.FOOD_PATH)
                .body(request)
                .exchange()
                .expectStatus().isUnauthorized();
        verifyResponse(responseSpec, expectedResponse);
    }

    @DirtyTest
    @MethodSource("putFoodTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testPutFood(String description,
            Long foodId,
            FoodRequest request,
            HttpStatus expectedStatus,
            Object expectedResponse) {
        var responseSpec = restTestClient.put()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, foodId))
                .body(request)
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus);
        if (expectedStatus.is2xxSuccessful()) {
            verifyResponse(responseSpec, (FoodResponse) expectedResponse);
            return;
        }
        verifyResponse(responseSpec, (ErrorResponse) expectedResponse);
    }

    @Test
    void testPutFood_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        FoodRequest request =
                new FoodRequest(UPDATE_NAME, UPDATE_BIGDECIMAL, UPDATE_BIGDECIMAL, null, UPDATE_FOOD_TYPE_ID);
        ErrorResponse expectedResponse = error(HttpStatus.UNAUTHORIZED, ApiResponses.AUTHENTICATION_REQUIRED_RESPONSE);
        var responseSpec = restTestClient.put()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, 1L))
                .body(request)
                .exchange()
                .expectStatus().isUnauthorized();
        verifyResponse(responseSpec, expectedResponse);
    }

    @DirtyTest
    @MethodSource("deleteByIdTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testDeleteById(String description,
            Long foodId,
            HttpStatus expectedStatus,
            Object expectedResponse) {
        var responseSpec = restTestClient.delete()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, foodId))
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus);
        verifyResponse(responseSpec, (ErrorResponse) expectedResponse);
    }

    @Test
    void testDeleteById_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        ErrorResponse expectedResponse = error(HttpStatus.UNAUTHORIZED, ApiResponses.AUTHENTICATION_REQUIRED_RESPONSE);
        var responseSpec = restTestClient.delete()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, TestEntityFactory.DEFAULT_ID))
                .exchange()
                .expectStatus().isUnauthorized();
        verifyResponse(responseSpec, expectedResponse);
    }

    private static Stream<Arguments> getByIdTestCases() {
        return Stream.of(
                Arguments.of("Successful food retrieval",
                        TestEntityFactory.DEFAULT_ID,
                        HttpStatus.OK,
                        TestEntityFactory.foodResponse()
                ),
                Arguments.of("Food not found by id",
                        UNKNOWN_ID,
                        HttpStatus.NOT_FOUND,
                        error(HttpStatus.NOT_FOUND, ApiResponses.RESOURCE_NOT_FOUND_RESPONSE)
                ),
                Arguments.of("Private food of another user not found by id",
                        PRIVATE_FOOD_ID,
                        HttpStatus.NOT_FOUND,
                        error(HttpStatus.NOT_FOUND, ApiResponses.RESOURCE_NOT_FOUND_RESPONSE)
                )
        );
    }

    private static Stream<Arguments> getAllTestCases() {
        return Stream.of(
                Arguments.of("Successful get all food",
                        null, null, null, null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(appleFoodResponse(), apple3FoodResponse(), TestEntityFactory.foodResponse()),
                                new PageResponse(20, 0, 3, 1))
                ),
                Arguments.of("Successful get all food with page size of 3",
                        null, 3, null, null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(appleFoodResponse(), apple3FoodResponse(), TestEntityFactory.foodResponse()),
                                new PageResponse(3, 0, 3, 1))
                ),
                Arguments.of("Successful get all food with page size of 1 and page number of 2",
                        2, 1, null, null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(TestEntityFactory.foodResponse()),
                                new PageResponse(1, 2, 3, 3))
                ),
                Arguments.of("Query unknown name should return empty object",
                        null, null, "name==\"unknown\"", null,
                        HttpStatus.OK,
                        new PagedFoodResponse(List.of(), new PageResponse(20, 0, 0, 0))
                ),
                Arguments.of("Query for apple",
                        null, null, "name==\"apple\"", null,
                        HttpStatus.OK,
                        new PagedFoodResponse(List.of(appleFoodResponse()), new PageResponse(20, 0, 1, 1))
                ),
                Arguments.of("Query for own foods (own==true)",
                        null, null, "own==true", null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(appleFoodResponse(), TestEntityFactory.foodResponse()),
                                new PageResponse(20, 0, 2, 1))
                ),
                Arguments.of("Query for non-own foods (own==false)",
                        null, null, "own==false", null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(apple3FoodResponse()),
                                new PageResponse(20, 0, 1, 1))
                ),
                Arguments.of("Query for private foods (isPrivate==true)",
                        null, null, "isPrivate==true", null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(),
                                new PageResponse(20, 0, 0, 0))
                ),
                Arguments.of("Query for foods containing aspartame (containsAspartame==true)",
                        null, null, "containsAspartame==true", null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(appleFoodResponse()),
                                new PageResponse(20, 0, 1, 1))
                ),
                Arguments.of("Query for foods containing gelatin (containsGelatin==true)",
                        null, null, "containsGelatin==true", null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(apple3FoodResponse()),
                                new PageResponse(20, 0, 1, 1))
                ),
                Arguments.of("Query for foods without aspartame or gelatin",
                        null, null, "containsAspartame==false;containsGelatin==false", null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(TestEntityFactory.foodResponse()),
                                new PageResponse(20, 0, 1, 1))
                ),
                Arguments.of("Query by macro value (carbohydrates=gt=50)",
                        null, null, "carbohydrates=gt=50", "carbohydrates,desc",
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(apple3FoodResponse()),
                                new PageResponse(20, 0, 1, 1))
                ),
                Arguments.of("Query by fat range (fat=lt=1)",
                        null, null, "fat=lt=1", null,
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(appleFoodResponse()),
                                new PageResponse(20, 0, 1, 1))
                ),
                Arguments.of("Sort ids in descending order",
                        null, null, null, "id,desc",
                        HttpStatus.OK,
                        new PagedFoodResponse(
                                List.of(apple3FoodResponse(), appleFoodResponse(), TestEntityFactory.foodResponse()),
                                new PageResponse(20, 0, 3, 1))
                ),
                Arguments.of("Invalid rsql query provided",
                        null, null, "invalid==\"apple\"", null,
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.INVALID_RSQL_RESPONSE)
                ),
                Arguments.of("Invalid own query argument provided",
                        null, null, "own==\"invalid\"", null,
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.INVALID_RSQL_RESPONSE)
                ),
                Arguments.of("Syntax error in provided rsql query",
                        null, null, "name LIKE \"apple\"", null,
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.INVALID_RSQL_RESPONSE)
                ),
                Arguments.of("Invalid rsql sort provided",
                        null, null, null, "invalid,desc",
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.INVALID_RSQL_RESPONSE)
                ),
                Arguments.of("Syntax error in provided rsql sort",
                        null, null, null, "invalid desc",
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.INVALID_RSQL_RESPONSE)
                ),
                Arguments.of("Invalid page size",
                        null, -1, null, null,
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.DEFAULT_RESPONSE)
                ),
                Arguments.of("Invalid page number",
                        -1, null, null, null,
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.DEFAULT_RESPONSE)
                )
        );
    }

    private static Stream<Arguments> postFoodTestCases() {
        return Stream.of(
                Arguments.of("Successful food creation",
                        new FoodRequest(TestEntityFactory.DEFAULT_FOOD_NAME,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                null,
                                TestEntityFactory.DEFAULT_ID),
                        HttpStatus.CREATED,
                        foodResponse(NEXT_AVAILABLE_FOOD_TYPE_ID,
                                BigDecimal.valueOf(100L).setScale(4, RoundingMode.HALF_UP))
                ),
                Arguments.of("Successful food creation without food type",
                        new FoodRequest(TestEntityFactory.DEFAULT_FOOD_NAME,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                null),
                        HttpStatus.CREATED,
                        new FoodResponse(NEXT_NEXT_AVAILABLE_FOOD_TYPE_ID,
                                TestEntityFactory.DEFAULT_FOOD_NAME,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                null,
                                null,
                                true,
                                false)
                ),
                Arguments.of("Successful private food creation",
                        new FoodRequest(TestEntityFactory.DEFAULT_FOOD_NAME,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                null,
                                TestEntityFactory.DEFAULT_ID,
                                true),
                        HttpStatus.CREATED,
                        new FoodResponse(NEXT_AVAILABLE_FOOD_TYPE_ID,
                                TestEntityFactory.DEFAULT_FOOD_NAME,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                BigDecimal.valueOf(100L).setScale(4, RoundingMode.HALF_UP),
                                TestEntityFactory.DEFAULT_FOOD_TYPE_NAME,
                                TestEntityFactory.DEFAULT_INTEGER_VALUE,
                                true,
                                true)
                ),
                Arguments.of("Successful food creation with macros and ingredient flags",
                        FoodRequest.builder()
                                .name(TestEntityFactory.DEFAULT_FOOD_NAME)
                                .protein(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                                .calories(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                                .phenylalanine(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                                .fat(BigDecimal.valueOf(2.50))
                                .saturatedFat(BigDecimal.valueOf(0.80))
                                .carbohydrates(BigDecimal.valueOf(25.00))
                                .sugars(BigDecimal.valueOf(10.00))
                                .fiber(BigDecimal.valueOf(3.00))
                                .salt(BigDecimal.valueOf(0.25))
                                .sodium(BigDecimal.valueOf(100.00))
                                .containsAspartame(true)
                                .containsGelatin(true)
                                .build(),
                        HttpStatus.CREATED,
                        FoodResponse.builder()
                                .id(NEXT_AVAILABLE_FOOD_TYPE_ID)
                                .name(TestEntityFactory.DEFAULT_FOOD_NAME)
                                .protein(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                                .calories(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                                .phenylalanine(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                                .fat(BigDecimal.valueOf(2.50))
                                .saturatedFat(BigDecimal.valueOf(0.80))
                                .carbohydrates(BigDecimal.valueOf(25.00))
                                .sugars(BigDecimal.valueOf(10.00))
                                .fiber(BigDecimal.valueOf(3.00))
                                .salt(BigDecimal.valueOf(0.25))
                                .sodium(BigDecimal.valueOf(100.00))
                                .canEdit(true)
                                .isPrivate(false)
                                .containsAspartame(true)
                                .containsGelatin(true)
                                .build()
                ),
                Arguments.of("Negative macro value provided",
                        FoodRequest.builder()
                                .name(TestEntityFactory.DEFAULT_FOOD_NAME)
                                .protein(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                                .calories(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                                .fat(BigDecimal.valueOf(-1))
                                .foodTypeId(TestEntityFactory.DEFAULT_ID)
                                .build(),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, "fat: must be greater than or equal to 0")
                ),
                Arguments.of("Food name missing",
                        new FoodRequest(null,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                null,
                                TestEntityFactory.DEFAULT_ID),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.MUST_NOT_BE_BLANK_RESPONSE.formatted("name"))
                ),
                Arguments.of("Food protein missing",
                        new FoodRequest(TestEntityFactory.DEFAULT_FOOD_NAME,
                                null,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                null,
                                TestEntityFactory.DEFAULT_ID),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST,
                                ApiResponses.MUST_NOT_BE_NULL_RESPONSE.formatted("protein"))
                ),
                Arguments.of("Food calories missing",
                        new FoodRequest(TestEntityFactory.DEFAULT_FOOD_NAME,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                null,
                                null,
                                TestEntityFactory.DEFAULT_ID),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST,
                                ApiResponses.MUST_NOT_BE_NULL_RESPONSE.formatted("calories"))
                ),
                Arguments.of("Food type id and phenylalanine missing",
                        new FoodRequest(TestEntityFactory.DEFAULT_FOOD_NAME,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                null,
                                null),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.AT_LEAST_ONE_PRESENT_RESPONSE)
                ),
                Arguments.of("Food type not found",
                        new FoodRequest(TestEntityFactory.DEFAULT_FOOD_NAME,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                null,
                                UNKNOWN_ID),
                        HttpStatus.NOT_FOUND,
                        error(HttpStatus.NOT_FOUND, ApiResponses.RESOURCE_NOT_FOUND_RESPONSE)
                )
        );
    }

    private static Stream<Arguments> putFoodTestCases() {
        return Stream.of(
                Arguments.of("Successful update",
                        TestEntityFactory.DEFAULT_ID,
                        new FoodRequest(UPDATE_NAME, UPDATE_BIGDECIMAL, UPDATE_BIGDECIMAL, null, UPDATE_FOOD_TYPE_ID),
                        HttpStatus.OK,
                        foodResponse(TestEntityFactory.DEFAULT_ID,
                                UPDATE_NAME,
                                UPDATE_BIGDECIMAL,
                                UPDATE_BIGDECIMAL,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE)
                ),
                Arguments.of("Successful update without food type",
                        TestEntityFactory.DEFAULT_ID,
                        new FoodRequest(UPDATE_NAME, UPDATE_BIGDECIMAL, UPDATE_BIGDECIMAL, UPDATE_BIGDECIMAL, null),
                        HttpStatus.OK,
                        new FoodResponse(TestEntityFactory.DEFAULT_ID,
                                UPDATE_NAME,
                                UPDATE_BIGDECIMAL,
                                UPDATE_BIGDECIMAL,
                                UPDATE_BIGDECIMAL,
                                null,
                                null,
                                true,
                                false)
                ),
                Arguments.of("Successful update to private food",
                        TestEntityFactory.DEFAULT_ID,
                        new FoodRequest(UPDATE_NAME, UPDATE_BIGDECIMAL, UPDATE_BIGDECIMAL, null, UPDATE_FOOD_TYPE_ID,
                                true),
                        HttpStatus.OK,
                        new FoodResponse(TestEntityFactory.DEFAULT_ID,
                                UPDATE_NAME,
                                UPDATE_BIGDECIMAL,
                                UPDATE_BIGDECIMAL,
                                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                                TestEntityFactory.DEFAULT_FOOD_TYPE_NAME,
                                TestEntityFactory.DEFAULT_INTEGER_VALUE,
                                true,
                                true)
                ),
                Arguments.of("Successful update with macros and ingredient flags",
                        TestEntityFactory.DEFAULT_ID,
                        FoodRequest.builder()
                                .name(UPDATE_NAME)
                                .protein(UPDATE_BIGDECIMAL)
                                .calories(UPDATE_BIGDECIMAL)
                                .phenylalanine(UPDATE_BIGDECIMAL)
                                .fat(BigDecimal.valueOf(3.20))
                                .saturatedFat(BigDecimal.valueOf(1.10))
                                .carbohydrates(BigDecimal.valueOf(18.50))
                                .sugars(BigDecimal.valueOf(5.40))
                                .fiber(BigDecimal.valueOf(2.10))
                                .salt(BigDecimal.valueOf(0.40))
                                .sodium(BigDecimal.valueOf(160.00))
                                .containsAspartame(true)
                                .containsGelatin(true)
                                .build(),
                        HttpStatus.OK,
                        FoodResponse.builder()
                                .id(TestEntityFactory.DEFAULT_ID)
                                .name(UPDATE_NAME)
                                .protein(UPDATE_BIGDECIMAL)
                                .calories(UPDATE_BIGDECIMAL)
                                .phenylalanine(UPDATE_BIGDECIMAL)
                                .fat(BigDecimal.valueOf(3.20))
                                .saturatedFat(BigDecimal.valueOf(1.10))
                                .carbohydrates(BigDecimal.valueOf(18.50))
                                .sugars(BigDecimal.valueOf(5.40))
                                .fiber(BigDecimal.valueOf(2.10))
                                .salt(BigDecimal.valueOf(0.40))
                                .sodium(BigDecimal.valueOf(160.00))
                                .canEdit(true)
                                .isPrivate(false)
                                .containsAspartame(true)
                                .containsGelatin(true)
                                .build()
                ),
                Arguments.of("Negative macro value provided",
                        TestEntityFactory.DEFAULT_ID,
                        FoodRequest.builder()
                                .name(UPDATE_NAME)
                                .protein(UPDATE_BIGDECIMAL)
                                .calories(UPDATE_BIGDECIMAL)
                                .fat(BigDecimal.valueOf(-1))
                                .foodTypeId(UPDATE_FOOD_TYPE_ID)
                                .build(),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, "fat: must be greater than or equal to 0")
                ),
                Arguments.of("Food name missing",
                        TestEntityFactory.DEFAULT_ID,
                        new FoodRequest(null, UPDATE_BIGDECIMAL, UPDATE_BIGDECIMAL, null, UPDATE_FOOD_TYPE_ID),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.MUST_NOT_BE_BLANK_RESPONSE.formatted("name"))
                ),
                Arguments.of("Food protein missing",
                        TestEntityFactory.DEFAULT_ID,
                        new FoodRequest(UPDATE_NAME, null, UPDATE_BIGDECIMAL, null, UPDATE_FOOD_TYPE_ID),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST,
                                ApiResponses.MUST_NOT_BE_NULL_RESPONSE.formatted("protein"))
                ),
                Arguments.of("Food calories missing",
                        TestEntityFactory.DEFAULT_ID,
                        new FoodRequest(UPDATE_NAME, UPDATE_BIGDECIMAL, null, null, UPDATE_FOOD_TYPE_ID),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST,
                                ApiResponses.MUST_NOT_BE_NULL_RESPONSE.formatted("calories"))
                ),
                Arguments.of("Food type id and phenylalanine missing",
                        TestEntityFactory.DEFAULT_ID,
                        new FoodRequest(UPDATE_NAME, UPDATE_BIGDECIMAL, UPDATE_BIGDECIMAL, null, null),
                        HttpStatus.BAD_REQUEST,
                        error(HttpStatus.BAD_REQUEST, ApiResponses.AT_LEAST_ONE_PRESENT_RESPONSE)
                ),
                Arguments.of("Food type not found",
                        TestEntityFactory.DEFAULT_ID,
                        new FoodRequest(UPDATE_NAME, UPDATE_BIGDECIMAL, UPDATE_BIGDECIMAL, null, UNKNOWN_ID),
                        HttpStatus.NOT_FOUND,
                        error(HttpStatus.NOT_FOUND, ApiResponses.RESOURCE_NOT_FOUND_RESPONSE)
                ),
                Arguments.of("Private food of another user not found",
                        PRIVATE_FOOD_ID,
                        new FoodRequest(UPDATE_NAME, UPDATE_BIGDECIMAL, UPDATE_BIGDECIMAL, null, UPDATE_FOOD_TYPE_ID),
                        HttpStatus.NOT_FOUND,
                        error(HttpStatus.NOT_FOUND, ApiResponses.RESOURCE_NOT_FOUND_RESPONSE)
                )
        );
    }

    private static Stream<Arguments> deleteByIdTestCases() {
        return Stream.of(
                Arguments.of("Successful deletion",
                        TestEntityFactory.DEFAULT_ID,
                        HttpStatus.NO_CONTENT,
                        null
                ),
                Arguments.of("Food not found",
                        UNKNOWN_ID,
                        HttpStatus.NOT_FOUND,
                        error(HttpStatus.NOT_FOUND, ApiResponses.RESOURCE_NOT_FOUND_RESPONSE)
                ),
                Arguments.of("Private food of another user not found",
                        PRIVATE_FOOD_ID,
                        HttpStatus.NOT_FOUND,
                        error(HttpStatus.NOT_FOUND, ApiResponses.RESOURCE_NOT_FOUND_RESPONSE)
                )
        );
    }

    private static FoodResponse foodResponse(Long id, String name, BigDecimal protein, BigDecimal calories,
            BigDecimal phenylalanine) {
        return new FoodResponse(id,
                name,
                protein,
                calories,
                phenylalanine,
                TestEntityFactory.DEFAULT_FOOD_TYPE_NAME,
                TestEntityFactory.DEFAULT_INTEGER_VALUE,
                true,
                false);
    }

    private static FoodResponse foodResponse(Long id, BigDecimal phenylalanine) {
        return foodResponse(id,
                TestEntityFactory.DEFAULT_FOOD_NAME,
                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE,
                phenylalanine);
    }

    private static FoodResponse appleFoodResponse() {
        return FoodResponse.builder()
                .id(2L)
                .name("apple")
                .protein(BigDecimal.valueOf(.26))
                .calories(BigDecimal.valueOf(52))
                .phenylalanine(BigDecimal.valueOf(2.6))
                .fat(BigDecimal.valueOf(0.17))
                .saturatedFat(BigDecimal.valueOf(0.03))
                .carbohydrates(BigDecimal.valueOf(13.81))
                .sugars(BigDecimal.valueOf(10.39))
                .fiber(BigDecimal.valueOf(2.40))
                .salt(BigDecimal.ZERO)
                .sodium(BigDecimal.valueOf(1.00))
                .foodTypeName("testFoodType")
                .multiplier(10)
                .canEdit(true)
                .isPrivate(false)
                .containsAspartame(true)
                .containsGelatin(false)
                .build();
    }

    private static FoodResponse apple3FoodResponse() {
        return FoodResponse.builder()
                .id(4L)
                .name("apple3")
                .protein(BigDecimal.valueOf(.26))
                .calories(BigDecimal.valueOf(52))
                .phenylalanine(BigDecimal.valueOf(2.6))
                .fat(BigDecimal.valueOf(5.00))
                .saturatedFat(BigDecimal.valueOf(1.50))
                .carbohydrates(BigDecimal.valueOf(60.00))
                .sugars(BigDecimal.valueOf(30.00))
                .fiber(BigDecimal.valueOf(4.00))
                .salt(BigDecimal.valueOf(0.50))
                .sodium(BigDecimal.valueOf(200.00))
                .foodTypeName("testFoodType")
                .multiplier(10)
                .canEdit(false)
                .isPrivate(false)
                .containsAspartame(false)
                .containsGelatin(true)
                .build();
    }

}
