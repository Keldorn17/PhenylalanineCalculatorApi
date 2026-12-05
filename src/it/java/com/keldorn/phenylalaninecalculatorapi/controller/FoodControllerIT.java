package com.keldorn.phenylalaninecalculatorapi.controller;

import com.keldorn.phenylalaninecalculatorapi.BaseIntegrationTest;
import com.keldorn.phenylalaninecalculatorapi.annotation.DirtyTest;
import com.keldorn.phenylalaninecalculatorapi.constant.ApiRoutes;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

class FoodControllerIT extends BaseIntegrationTest {

    private static final Long PRIVATE_FOOD_ID = 5L;
    private static final Long UNKNOWN_ID = 99L;
    private static final Long NEXT_AVAILABLE_FOOD_ID = 6L;

    @MethodSource("getByIdTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testGetById(String description,
            Long foodId,
            HttpStatus expectedStatus,
            String expectedResponsePath) {
        restTestClient.get()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, foodId))
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody(String.class)
                .value(response -> assertJson(expectedResponsePath, response));
    }

    @Test
    void testGetById_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        restTestClient.get()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, TestEntityFactory.DEFAULT_ID))
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(String.class)
                .value(response -> assertJson("food/response/error_unauthorized.json", response));
    }

    @MethodSource("getAllTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testGetAll(String description,
            Integer pageNumber,
            Integer pageSize,
            String query,
            String sort,
            HttpStatus expectedStatus,
            String expectedResponsePath) {
        restTestClient.get()
                .uri(path(ApiRoutes.FOOD_PATH, pageNumber, pageSize, sort, query))
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody(String.class)
                .value(response -> assertJson(expectedResponsePath, response));
    }

    @Test
    @DirtyTest
    void testGetAll_shouldMatchNameOrFoodTypeName_whenFoodTypeIsNull() {
        String accessToken = getAccessToken();
        String foodName = "NoTypeTestFood";
        restTestClient.post()
                .uri(ApiRoutes.FOOD_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(loadText("food/request/post_food_no_type_search.json"))
                .headers(withBearer(accessToken))
                .exchange()
                .expectStatus().isCreated();
        String query = "name=ilike='%s' or foodTypeName=ilike='%s'".formatted(foodName, foodName);
        restTestClient.get()
                .uri(path(ApiRoutes.FOOD_PATH, null, null, null, query))
                .headers(withBearer(accessToken))
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(response -> assertJson("food/response/get_all_foods_no_type_search.json", response));
    }

    @DirtyTest
    @MethodSource("postFoodTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testPostFood(String description,
            String requestPath,
            HttpStatus expectedStatus,
            String expectedLocation,
            String expectedResponsePath) {
        var responseSpec = restTestClient.post()
                .uri(ApiRoutes.FOOD_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(loadText(requestPath))
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus);
        if (expectedLocation == null) {
            responseSpec.expectHeader().doesNotExist(HttpHeaders.LOCATION);
        } else {
            responseSpec.expectHeader().location(expectedLocation);
        }
        responseSpec.expectBody(String.class)
                .value(response -> assertJson(expectedResponsePath, response));
    }

    @Test
    @DirtyTest
    void testPostFood_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        restTestClient.post()
                .uri(ApiRoutes.FOOD_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(loadText("food/request/post_food.json"))
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(String.class)
                .value(response -> assertJson("food/response/error_unauthorized.json", response));
    }

    @DirtyTest
    @MethodSource("putFoodTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testPutFood(String description,
            Long foodId,
            String requestPath,
            HttpStatus expectedStatus,
            String expectedResponsePath) {
        restTestClient.put()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, foodId))
                .contentType(MediaType.APPLICATION_JSON)
                .body(loadText(requestPath))
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody(String.class)
                .value(response -> assertJson(expectedResponsePath, response));
    }

    @Test
    void testPutFood_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        restTestClient.put()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, TestEntityFactory.DEFAULT_ID))
                .contentType(MediaType.APPLICATION_JSON)
                .body(loadText("food/request/put_food.json"))
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(String.class)
                .value(response -> assertJson("food/response/error_unauthorized.json", response));
    }

    @DirtyTest
    @MethodSource("deleteByIdTestCases")
    @ParameterizedTest(name = "{index} - {0}")
    void testDeleteById(String description,
            Long foodId,
            HttpStatus expectedStatus,
            String expectedResponsePath) {
        restTestClient.delete()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, foodId))
                .headers(withBearer(getAccessToken()))
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody(String.class)
                .value(response -> assertJson(expectedResponsePath, response));
    }

    @Test
    void testDeleteById_shouldReturn401FromSecurityLayer_whenTokenIsMissing() {
        restTestClient.delete()
                .uri(path(ApiRoutes.FOOD_PATH_BY_ID, TestEntityFactory.DEFAULT_ID))
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(String.class)
                .value(response -> assertJson("food/response/error_unauthorized.json", response));
    }

    private static Stream<Arguments> getByIdTestCases() {
        return Stream.of(
                Arguments.of("Successful food retrieval",
                        TestEntityFactory.DEFAULT_ID,
                        HttpStatus.OK,
                        "food/response/get_food_by_id.json"
                ),
                Arguments.of("Food not found by id",
                        UNKNOWN_ID,
                        HttpStatus.NOT_FOUND,
                        "food/response/error_not_found.json"
                ),
                Arguments.of("Private food of another user not found by id",
                        PRIVATE_FOOD_ID,
                        HttpStatus.NOT_FOUND,
                        "food/response/error_not_found.json"
                )
        );
    }

    private static Stream<Arguments> getAllTestCases() {
        return Stream.of(
                Arguments.of("Successful get all food",
                        null, null, null, null,
                        HttpStatus.OK,
                        "food/response/get_all_foods.json"
                ),
                Arguments.of("Successful get all food with page size of 3",
                        null, 3, null, null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_size_3.json"
                ),
                Arguments.of("Successful get all food with page size of 1 and page number of 2",
                        2, 1, null, null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_page_2_size_1.json"
                ),
                Arguments.of("Query unknown name should return empty object",
                        null, null, "name==\"unknown\"", null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_empty.json"
                ),
                Arguments.of("Query for apple",
                        null, null, "name==\"apple\"", null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_apple.json"
                ),
                Arguments.of("Query for own foods (own==true)",
                        null, null, "own==true", null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_own.json"
                ),
                Arguments.of("Query for non-own foods (own==false)",
                        null, null, "own==false", null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_apple3.json"
                ),
                Arguments.of("Query for private foods (isPrivate==true)",
                        null, null, "isPrivate==true", null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_empty.json"
                ),
                Arguments.of("Query for foods containing aspartame (containsAspartame==true)",
                        null, null, "containsAspartame==true", null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_apple.json"
                ),
                Arguments.of("Query for foods containing gelatin (containsGelatin==true)",
                        null, null, "containsGelatin==true", null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_apple3.json"
                ),
                Arguments.of("Query for foods without aspartame or gelatin",
                        null, null, "containsAspartame==false;containsGelatin==false", null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_test_food.json"
                ),
                Arguments.of("Query by macro value (carbohydrates=gt=50)",
                        null, null, "carbohydrates=gt=50", "carbohydrates,desc",
                        HttpStatus.OK,
                        "food/response/get_all_foods_apple3.json"
                ),
                Arguments.of("Query by fat range (fat=lt=1)",
                        null, null, "fat=lt=1", null,
                        HttpStatus.OK,
                        "food/response/get_all_foods_apple.json"
                ),
                Arguments.of("Sort ids in descending order",
                        null, null, null, "id,desc",
                        HttpStatus.OK,
                        "food/response/get_all_foods_id_desc.json"
                ),
                Arguments.of("Invalid rsql query provided",
                        null, null, "invalid==\"apple\"", null,
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_invalid_rsql.json"
                ),
                Arguments.of("Invalid own query argument provided",
                        null, null, "own==\"invalid\"", null,
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_invalid_rsql.json"
                ),
                Arguments.of("Syntax error in provided rsql query",
                        null, null, "name LIKE \"apple\"", null,
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_invalid_rsql.json"
                ),
                Arguments.of("Invalid rsql sort provided",
                        null, null, null, "invalid,desc",
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_invalid_rsql.json"
                ),
                Arguments.of("Syntax error in provided rsql sort",
                        null, null, null, "invalid desc",
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_invalid_rsql.json"
                ),
                Arguments.of("Invalid page size",
                        null, -1, null, null,
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_invalid_params.json"
                ),
                Arguments.of("Invalid page number",
                        -1, null, null, null,
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_invalid_params.json"
                )
        );
    }

    private static Stream<Arguments> postFoodTestCases() {
        String createdLocation = ApiRoutes.FOOD_PATH + "/" + NEXT_AVAILABLE_FOOD_ID;
        return Stream.of(
                Arguments.of("Successful food creation",
                        "food/request/post_food.json",
                        HttpStatus.CREATED,
                        createdLocation,
                        "food/response/post_food.json"
                ),
                Arguments.of("Successful food creation without food type",
                        "food/request/post_food_without_type.json",
                        HttpStatus.CREATED,
                        createdLocation,
                        "food/response/post_food_without_type.json"
                ),
                Arguments.of("Successful private food creation",
                        "food/request/post_food_private.json",
                        HttpStatus.CREATED,
                        createdLocation,
                        "food/response/post_food_private.json"
                ),
                Arguments.of("Successful food creation with macros and ingredient flags",
                        "food/request/post_food_with_macros.json",
                        HttpStatus.CREATED,
                        createdLocation,
                        "food/response/post_food_with_macros.json"
                ),
                Arguments.of("Negative macro value provided",
                        "food/request/post_food_negative_fat.json",
                        HttpStatus.BAD_REQUEST,
                        null,
                        "food/response/error_negative_fat.json"
                ),
                Arguments.of("Food name missing",
                        "food/request/post_food_missing_name.json",
                        HttpStatus.BAD_REQUEST,
                        null,
                        "food/response/error_missing_name.json"
                ),
                Arguments.of("Food protein missing",
                        "food/request/post_food_missing_protein.json",
                        HttpStatus.BAD_REQUEST,
                        null,
                        "food/response/error_missing_protein.json"
                ),
                Arguments.of("Food calories missing",
                        "food/request/post_food_missing_calories.json",
                        HttpStatus.BAD_REQUEST,
                        null,
                        "food/response/error_missing_calories.json"
                ),
                Arguments.of("Food type id and phenylalanine missing",
                        "food/request/post_food_missing_phe_and_type.json",
                        HttpStatus.BAD_REQUEST,
                        null,
                        "food/response/error_at_least_one_present.json"
                ),
                Arguments.of("Food type not found",
                        "food/request/post_food_unknown_type.json",
                        HttpStatus.NOT_FOUND,
                        null,
                        "food/response/error_not_found.json"
                )
        );
    }

    private static Stream<Arguments> putFoodTestCases() {
        return Stream.of(
                Arguments.of("Successful update",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food.json",
                        HttpStatus.OK,
                        "food/response/put_food.json"
                ),
                Arguments.of("Successful update without food type",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food_without_type.json",
                        HttpStatus.OK,
                        "food/response/put_food_without_type.json"
                ),
                Arguments.of("Successful update to private food",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food_private.json",
                        HttpStatus.OK,
                        "food/response/put_food_private.json"
                ),
                Arguments.of("Successful update with macros and ingredient flags",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food_with_macros.json",
                        HttpStatus.OK,
                        "food/response/put_food_with_macros.json"
                ),
                Arguments.of("Negative macro value provided",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food_negative_fat.json",
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_negative_fat.json"
                ),
                Arguments.of("Food name missing",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food_missing_name.json",
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_missing_name.json"
                ),
                Arguments.of("Food protein missing",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food_missing_protein.json",
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_missing_protein.json"
                ),
                Arguments.of("Food calories missing",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food_missing_calories.json",
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_missing_calories.json"
                ),
                Arguments.of("Food type id and phenylalanine missing",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food_missing_phe_and_type.json",
                        HttpStatus.BAD_REQUEST,
                        "food/response/error_at_least_one_present.json"
                ),
                Arguments.of("Food type not found",
                        TestEntityFactory.DEFAULT_ID,
                        "food/request/put_food_unknown_type.json",
                        HttpStatus.NOT_FOUND,
                        "food/response/error_not_found.json"
                ),
                Arguments.of("Private food of another user not found",
                        PRIVATE_FOOD_ID,
                        "food/request/put_food.json",
                        HttpStatus.NOT_FOUND,
                        "food/response/error_not_found.json"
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
                        "food/response/error_not_found.json"
                ),
                Arguments.of("Private food of another user not found",
                        PRIVATE_FOOD_ID,
                        HttpStatus.NOT_FOUND,
                        "food/response/error_not_found.json"
                )
        );
    }

}
