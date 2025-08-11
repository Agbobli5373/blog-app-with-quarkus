package security;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class JwtAuthTest {

    @Test
    @TestSecurity(user = "testuser", roles = "user")
    void testAuthenticatedEndpointWithTestSecurity() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Test\",\"content\":\"Test content\",\"tags\":\"test\"}")
                .when()
                .post("/api/posts")
                .then()
                .statusCode(201);
    }

    @Test
    void testUnauthenticatedEndpoint() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"title\":\"Test\",\"content\":\"Test content\",\"tags\":\"test\"}")
                .when()
                .post("/api/posts")
                .then()
                .statusCode(401);
    }
}