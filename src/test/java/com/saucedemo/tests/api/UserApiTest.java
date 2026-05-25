package com.saucedemo.tests.api;

import com.saucedemo.api.assertions.ApiAssertions;
import com.saucedemo.api.client.BaseApiTest;
import com.saucedemo.api.models.request.CreateUserRequest;
import com.saucedemo.api.models.request.UpdateUserRequest;
import com.saucedemo.api.models.response.CreateUserResponse;
import com.saucedemo.api.models.response.SingleUserResponse;
import com.saucedemo.api.models.response.UpdateUserResponse;
import com.saucedemo.api.models.response.UserListResponse;
import com.saucedemo.api.services.UserService;
import com.saucedemo.api.utils.ApiConstants;
import com.saucedemo.api.utils.ResponseDeserializer;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.assertj.core.api.Assertions;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * UserApiTest — end-to-end API tests for the /api/users resource (ReqRes).
 *
 * Architecture contract enforced in this class:
 *  ✔ Tests call UserService methods only — zero raw HTTP / RestAssured.
 *  ✔ All HTTP assertions go through ApiAssertions — zero inline assertThat on raw status.
 *  ✔ Request bodies are built via the Builder pattern — zero inline JSON strings.
 *  ✔ All endpoint strings are in UserService — zero hardcoded paths here.
 *  ✔ No WebDriver, no browser, no UI dependency — extends BaseApiTest.
 *
 * Test coverage:
 *  GET    — list (paged), single user, non-existent user, response time, model deserialisation
 *  POST   — create user, response schema, model mapping
 *  PUT    — full update, updatedAt presence
 *  PATCH  — partial update (job only), updatedAt presence
 *  DELETE — 204 No Content, empty body
 */
public class UserApiTest extends BaseApiTest {

    private static final Logger log = LogManager.getLogger(UserApiTest.class);

    // Service under test — stateless, safe to share across test methods
    private UserService userService;

    @BeforeClass
    @Override
    public void initApiLayer() {
        super.initApiLayer();
        userService = new UserService();
    }

    // =========================================================================
    // GET — List users
    // =========================================================================

    @Test(description = "GET /api/users?page=1 should return HTTP 200 with a non-empty user array",
          groups = {"api", "users", "smoke"})
    public void testGetUsersPageOneShouldReturn200() {
        Response response = userService.getUsers(ApiConstants.PAGE_ONE);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);
        ApiAssertions.assertJsonContentType(response);
        ApiAssertions.assertFieldEquals(response, "page", ApiConstants.PAGE_ONE);
        ApiAssertions.assertArrayNotEmpty(response, "data");
    }

    @Test(description = "GET /api/users?page=2 should return the second page of results",
          groups = {"api", "users"})
    public void testGetUsersPageTwoShouldReturn200() {
        Response response = userService.getUsers(ApiConstants.PAGE_TWO);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);
        ApiAssertions.assertFieldEquals(response, "page", ApiConstants.PAGE_TWO);
        ApiAssertions.assertArrayNotEmpty(response, "data");
    }

    @Test(description = "GET /api/users should include pagination metadata (total, per_page, total_pages)",
          groups = {"api", "users"})
    public void testGetUsersShouldIncludePaginationMetadata() {
        Response response = userService.getUsers(ApiConstants.PAGE_ONE);
        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);

        UserListResponse body = ResponseDeserializer.as(response, UserListResponse.class);

        Assertions.assertThat(body.getTotal())
                  .as("total users should be positive").isGreaterThan(0);
        Assertions.assertThat(body.getTotalPages())
                  .as("total_pages should be positive").isGreaterThan(0);
        Assertions.assertThat(body.getPerPage())
                  .as("per_page should be positive").isGreaterThan(0);
        Assertions.assertThat(body.getData())
                  .as("data list should not be null").isNotNull();
    }

    @Test(description = "GET /api/users?page=1 should respond within the acceptable time threshold",
          groups = {"api", "users", "performance"})
    public void testGetUsersResponseTimeShouldBeWithinThreshold() {
        Response response = userService.getUsers(ApiConstants.PAGE_ONE);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);
        ApiAssertions.assertResponseTimeWithin(response, ApiConstants.MAX_RESPONSE_TIME_MS);
    }

    // =========================================================================
    // GET — Single user
    // =========================================================================

    @Test(description = "GET /api/users/2 should return 200 with correct user data",
          groups = {"api", "users", "smoke"})
    public void testGetSingleExistingUserShouldReturn200() {
        Response response = userService.getUserById(ApiConstants.EXISTING_USER_ID);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);
        ApiAssertions.assertJsonContentType(response);
        ApiAssertions.assertFieldEquals(response, "data.id", ApiConstants.EXISTING_USER_ID);
        ApiAssertions.assertFieldNotEmpty(response, "data.email");
        ApiAssertions.assertFieldNotEmpty(response, "data.first_name");
        ApiAssertions.assertFieldNotEmpty(response, "data.last_name");
    }

    @Test(description = "GET /api/users/2 response should deserialise into a valid SingleUserResponse",
          groups = {"api", "users"})
    public void testGetSingleUserModelDeserialisation() {
        Response response = userService.getUserById(ApiConstants.EXISTING_USER_ID);
        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);

        SingleUserResponse body = ResponseDeserializer.as(response, SingleUserResponse.class);

        Assertions.assertThat(body.getData()).isNotNull();
        Assertions.assertThat(body.getData().getId())
                  .isEqualTo(ApiConstants.EXISTING_USER_ID);
        Assertions.assertThat(body.getData().getEmail())
                  .as("email should contain @").contains("@");
        Assertions.assertThat(body.getData().getFirstName()).isNotBlank();
        Assertions.assertThat(body.getData().getLastName()).isNotBlank();
    }

    @Test(description = "GET /api/users with unknown ID should return 404",
          groups = {"api", "users", "negative"})
    public void testGetNonExistentUserShouldReturn404() {
        Response response = userService.getUserById(ApiConstants.NON_EXISTENT_USER_ID);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_NOT_FOUND);
    }

    // =========================================================================
    // GET — Data-driven: multiple valid user IDs
    // =========================================================================

    @DataProvider(name = "validUserIds")
    public Object[][] validUserIds() {
        return new Object[][] { {1}, {2}, {3}, {6} };
    }

    @Test(dataProvider = "validUserIds",
          description = "GET /api/users/{id} should return 200 for each known user ID",
          groups = {"api", "users"})
    public void testGetUserByIdParametrised(int userId) {
        Response response = userService.getUserById(userId);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);
        ApiAssertions.assertFieldEquals(response, "data.id", userId);
    }

    // =========================================================================
    // POST — Create user
    // =========================================================================

    @Test(description = "POST /api/users should create a user and return HTTP 201",
          groups = {"api", "users", "smoke"})
    public void testCreateUserShouldReturn201() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Priya Mehta")
                .job("Senior SDET")
                .build();

        Response response = userService.createUser(request);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_CREATED);
        ApiAssertions.assertJsonContentType(response);
        ApiAssertions.assertFieldEquals(response, "name", "Priya Mehta");
        ApiAssertions.assertFieldEquals(response, "job", "Senior SDET");
        ApiAssertions.assertFieldNotEmpty(response, "id");
        ApiAssertions.assertFieldNotEmpty(response, "createdAt");
    }

    @Test(description = "POST /api/users response should deserialise into CreateUserResponse",
          groups = {"api", "users"})
    public void testCreateUserModelMapping() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Arjun Shah")
                .job("QA Automation Engineer")
                .build();

        Response response = userService.createUser(request);
        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_CREATED);

        CreateUserResponse body = ResponseDeserializer.as(response, CreateUserResponse.class);

        Assertions.assertThat(body.getName()).isEqualTo("Arjun Shah");
        Assertions.assertThat(body.getJob()).isEqualTo("QA Automation Engineer");
        Assertions.assertThat(body.getId()).as("id should be server-generated").isNotBlank();
        Assertions.assertThat(body.getCreatedAt()).as("createdAt timestamp should be present").isNotBlank();
    }

    // =========================================================================
    // PUT — Full update
    // =========================================================================

    @Test(description = "PUT /api/users/2 should replace user data and return 200 with updated fields",
          groups = {"api", "users", "smoke"})
    public void testFullUpdateUserShouldReturn200() {
        UpdateUserRequest request = UpdateUserRequest.builder()
                .name("Kavita Rao")
                .job("Principal QA Engineer")
                .build();

        Response response = userService.updateUser(ApiConstants.EXISTING_USER_ID, request);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);
        ApiAssertions.assertJsonContentType(response);
        ApiAssertions.assertFieldEquals(response, "name", "Kavita Rao");
        ApiAssertions.assertFieldEquals(response, "job", "Principal QA Engineer");
        ApiAssertions.assertFieldNotEmpty(response, "updatedAt");
    }

    @Test(description = "PUT /api/users/2 response should deserialise into UpdateUserResponse with updatedAt",
          groups = {"api", "users"})
    public void testFullUpdateUserModelDeserialisation() {
        UpdateUserRequest request = UpdateUserRequest.builder()
                .name("Rohan Joshi")
                .job("Test Lead")
                .build();

        Response response = userService.updateUser(ApiConstants.EXISTING_USER_ID, request);
        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);

        UpdateUserResponse body = ResponseDeserializer.as(response, UpdateUserResponse.class);
        Assertions.assertThat(body.getUpdatedAt())
                  .as("updatedAt timestamp must be present after PUT").isNotBlank();
        Assertions.assertThat(body.getName()).isEqualTo("Rohan Joshi");
        Assertions.assertThat(body.getJob()).isEqualTo("Test Lead");
    }

    // =========================================================================
    // PATCH — Partial update
    // =========================================================================

    @Test(description = "PATCH /api/users/2 with only job should return 200 and echo the new job",
          groups = {"api", "users", "smoke"})
    public void testPartialUpdateJobOnlyShouldReturn200() {
        // Only job is set; name is intentionally omitted to exercise NON_NULL serialisation
        UpdateUserRequest request = UpdateUserRequest.builder()
                .job("Staff Engineer")
                .build();

        Response response = userService.patchUser(ApiConstants.EXISTING_USER_ID, request);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);
        ApiAssertions.assertFieldEquals(response, "job", "Staff Engineer");
        ApiAssertions.assertFieldNotEmpty(response, "updatedAt");
    }

    @Test(description = "PATCH /api/users/2 with only name should return 200 and echo the new name",
          groups = {"api", "users"})
    public void testPartialUpdateNameOnlyShouldReturn200() {
        UpdateUserRequest request = UpdateUserRequest.builder()
                .name("Ananya Nair")
                .build();

        Response response = userService.patchUser(ApiConstants.EXISTING_USER_ID, request);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_OK);
        ApiAssertions.assertFieldEquals(response, "name", "Ananya Nair");
        ApiAssertions.assertFieldNotEmpty(response, "updatedAt");
    }

    // =========================================================================
    // DELETE
    // =========================================================================

    @Test(description = "DELETE /api/users/2 should return 204 No Content",
          groups = {"api", "users", "smoke"})
    public void testDeleteUserShouldReturn204() {
        Response response = userService.deleteUser(ApiConstants.EXISTING_USER_ID);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_NO_CONTENT);
    }

    @Test(description = "DELETE /api/users/2 response body should be empty",
          groups = {"api", "users"})
    public void testDeleteUserResponseBodyShouldBeEmpty() {
        Response response = userService.deleteUser(ApiConstants.EXISTING_USER_ID);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_NO_CONTENT);
        Assertions.assertThat(response.getBody().asString())
                  .as("204 No Content response must have an empty body")
                  .isBlank();
    }

    @Test(description = "DELETE /api/users/2 response time should be within threshold",
          groups = {"api", "users", "performance"})
    public void testDeleteUserResponseTimeShouldBeWithinThreshold() {
        Response response = userService.deleteUser(ApiConstants.EXISTING_USER_ID);

        ApiAssertions.assertStatusCode(response, ApiConstants.HTTP_NO_CONTENT);
        ApiAssertions.assertResponseTimeWithin(response, ApiConstants.MAX_RESPONSE_TIME_MS);
    }
}
