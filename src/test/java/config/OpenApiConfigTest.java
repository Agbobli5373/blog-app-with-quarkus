package config;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Test for OpenAPI configuration and documentation endpoints
 */
@QuarkusTest
public class OpenApiConfigTest {

    @Test
    public void testOpenApiSpecificationEndpoint() {
        given()
                .when()
                .get("/q/openapi")
                .then()
                .statusCode(200)
                .contentType("application/yaml;charset=UTF-8")
                .body(containsString("title: Modern Blog API"))
                .body(containsString("version: 1.0.0"))
                .body(containsString("comprehensive REST API"))
                .body(containsString("type: http"))
                .body(containsString("scheme: bearer"))
                .body(containsString("bearerFormat: JWT"));
    }

    @Test
    public void testSwaggerUiEndpoint() {
        given()
                .when()
                .get("/api/swagger-ui")
                .then()
                .statusCode(200)
                .contentType("text/html");
    }

    @Test
    public void testOpenApiYamlEndpoint() {
        given()
                .when()
                .get("/q/openapi?format=yaml")
                .then()
                .statusCode(200)
                .contentType("application/yaml;charset=UTF-8")
                .body(containsString("title: Modern Blog API"))
                .body(containsString("version: 1.0.0"));
    }

    @Test
    public void testOpenApiJsonEndpoint() {
        given()
                .when()
                .get("/q/openapi?format=json")
                .then()
                .statusCode(200)
                .contentType("application/json;charset=UTF-8")
                .body("info.title", equalTo("Modern Blog API"))
                .body("info.version", equalTo("1.0.0"))
                .body("info.description", containsString("comprehensive REST API"))
                .body("components.securitySchemes.jwt.type", equalTo("http"))
                .body("components.securitySchemes.jwt.scheme", equalTo("bearer"))
                .body("components.securitySchemes.jwt.bearerFormat", equalTo("JWT"));
    }
}