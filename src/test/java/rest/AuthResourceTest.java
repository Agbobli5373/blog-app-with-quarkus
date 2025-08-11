package rest;

import dto.auth.LoginRequest;
import dto.auth.RegisterRequest;
import dto.auth.TokenRefreshRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class AuthResourceTest {

    @Test
    void testRegisterSuccess() {
        RegisterRequest request = new RegisterRequest("newuser", "newuser@example.com", "password123");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(201)
                .body("access_token", notNullValue())
                .body("refresh_token", notNullValue())
                .body("token_type", equalTo("Bearer"))
                .body("expires_in", notNullValue())
                .body("user.username", equalTo("newuser"))
                .body("user.email", equalTo("newuser@example.com"));
    }

    @Test
    void testRegisterDuplicateUsername() {
        RegisterRequest request = new RegisterRequest("john_doe", "different@example.com", "password123");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(409)
                .body("success", equalTo(false))
                .body("message", equalTo("Username already exists"));
    }

    @Test
    void testRegisterDuplicateEmail() {
        RegisterRequest request = new RegisterRequest("differentuser", "john@example.com", "password123");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(409)
                .body("success", equalTo(false))
                .body("message", equalTo("Email already exists"));
    }

    @Test
    void testRegisterInvalidData() {
        RegisterRequest request = new RegisterRequest("ab", "invalid-email", "123");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(400);
    }

    @Test
    void testLoginSuccess() {
        LoginRequest request = new LoginRequest("john_doe", "password");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("access_token", notNullValue())
                .body("refresh_token", notNullValue())
                .body("token_type", equalTo("Bearer"))
                .body("expires_in", notNullValue())
                .body("user.username", equalTo("john_doe"))
                .body("user.email", equalTo("john@example.com"));
    }

    @Test
    void testLoginInvalidCredentials() {
        LoginRequest request = new LoginRequest("john_doe", "wrongpassword");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", containsString("Invalid"));
    }

    @Test
    void testLoginNonexistentUser() {
        LoginRequest request = new LoginRequest("nonexistent", "password");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(401)
                .body("success", equalTo(false));
    }

    @Test
    void testRefreshTokenSuccess() {
        // First login to get a refresh token
        LoginRequest loginRequest = new LoginRequest("john_doe", "password");

        String refreshToken = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("refresh_token");

        // Use refresh token to get new access token
        TokenRefreshRequest refreshRequest = new TokenRefreshRequest(refreshToken);

        given()
                .contentType(ContentType.JSON)
                .body(refreshRequest)
                .when()
                .post("/api/auth/refresh")
                .then()
                .statusCode(200)
                .body("access_token", notNullValue())
                .body("token_type", equalTo("Bearer"))
                .body("expires_in", notNullValue());
    }

    @Test
    void testRefreshTokenInvalid() {
        TokenRefreshRequest request = new TokenRefreshRequest("invalid.refresh.token");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/auth/refresh")
                .then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", containsString("Invalid"));
    }

    @Test
    void testLogoutSuccess() {
        // First login to get an access token
        LoginRequest loginRequest = new LoginRequest("john_doe", "password");

        String accessToken = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("access_token");

        // Logout with the access token
        given()
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .post("/api/auth/logout")
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("message", equalTo("Logout successful"));
    }

    @Test
    void testLogoutWithoutToken() {
        given()
                .when()
                .post("/api/auth/logout")
                .then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("Authorization header required"));
    }

    @Test
    void testLogoutWithInvalidToken() {
        given()
                .header("Authorization", "Bearer invalid.token.here")
                .when()
                .post("/api/auth/logout")
                .then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", containsString("Invalid"));
    }
}