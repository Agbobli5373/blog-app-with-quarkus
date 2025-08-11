package rest;

import dto.blog.CreateBlogPostRequest;
import dto.blog.UpdateBlogPostRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import model.BlogPost;
import model.Comment;
import model.Like;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.transaction.Transactional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class BlogResourceTest {

    private User testUser;
    private User otherUser;
    private BlogPost testPost;

    @BeforeEach
    @Transactional
    void setUp() {
        // Clean up existing data in correct order to handle foreign key constraints
        Comment.deleteAll();
        Like.deleteAll();
        BlogPost.deleteAll();
        User.deleteAll();

        // Create test user
        testUser = new User();
        testUser.username = "testuser";
        testUser.email = "test@example.com";
        testUser.passwordHash = "$2a$10$example.hash";
        testUser.persist();

        // Create another user for authorization tests
        otherUser = new User();
        otherUser.username = "otheruser";
        otherUser.email = "other@example.com";
        otherUser.passwordHash = "$2a$10$example.hash";
        otherUser.persist();

        // Create test blog post
        testPost = new BlogPost();
        testPost.title = "Test Blog Post";
        testPost.content = "This is a test blog post content for testing purposes.";
        testPost.tags = "test,java,programming";
        testPost.author = testUser;
        testPost.persist();

    }

    @Test
    void testGetPosts_Success() {
        given()
                .when()
                .get("/api/posts")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("success", is(true))
                .body("data.posts", hasSize(1))
                .body("data.posts[0].id", notNullValue())
                .body("data.posts[0].title", equalTo("Test Blog Post"))
                .body("data.posts[0].preview", containsString("This is a test blog post"))
                .body("data.posts[0].tags", hasSize(3))
                .body("data.posts[0].tags", hasItems("test", "java", "programming"))
                .body("data.posts[0].author.username", equalTo("testuser"))
                .body("data.posts[0].like_count", equalTo(0))
                .body("data.posts[0].comment_count", equalTo(0))
                .body("data.posts[0].is_liked", nullValue())
                .body("data.pagination.page", equalTo(0))
                .body("data.pagination.size", equalTo(10))
                .body("data.pagination.total", equalTo(1))
                .body("data.pagination.totalPages", equalTo(1))
                .body("data.pagination.hasNext", is(false))
                .body("data.pagination.hasPrevious", is(false));
    }

    @Test
    void testGetPosts_WithPagination() {
        given()
                .queryParam("page", 0)
                .queryParam("size", 5)
                .when()
                .get("/api/posts")
                .then()
                .statusCode(200)
                .body("data.pagination.page", equalTo(0))
                .body("data.pagination.size", equalTo(5));
    }

    @Test
    void testGetPosts_WithSearch() {
        given()
                .queryParam("search", "test")
                .when()
                .get("/api/posts")
                .then()
                .statusCode(200)
                .body("data.posts", hasSize(1))
                .body("data.posts[0].title", containsString("Test"));
    }

    @Test
    void testGetPosts_WithTag() {
        given()
                .queryParam("tag", "java")
                .when()
                .get("/api/posts")
                .then()
                .statusCode(200)
                .body("data.posts", hasSize(1))
                .body("data.posts[0].tags", hasItem("java"));
    }

    @Test
    void testGetPosts_InvalidPagination() {
        given()
                .queryParam("page", -1)
                .when()
                .get("/api/posts")
                .then()
                .statusCode(400);
    }

    @Test
    void testGetPost_Success() {
        given()
                .pathParam("id", testPost.id)
                .when()
                .get("/api/posts/{id}")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("success", is(true))
                .body("data.id", equalTo(testPost.id.intValue()))
                .body("data.title", equalTo("Test Blog Post"))
                .body("data.content", equalTo("This is a test blog post content for testing purposes."))
                .body("data.tags", hasSize(3))
                .body("data.author.username", equalTo("testuser"))
                .body("data.like_count", equalTo(0))
                .body("data.comment_count", equalTo(0))
                .body("data.is_liked", nullValue());
    }

    @Test
    void testGetPost_NotFound() {
        given()
                .pathParam("id", 999L)
                .when()
                .get("/api/posts/{id}")
                .then()
                .statusCode(404)
                .body("success", is(false))
                .body("message", equalTo("Blog post not found"));
    }

    @Test
    @TestSecurity(user = "testuser", roles = "user")
    void testCreatePost_Success() {
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                "New Blog Post",
                "This is the content of a new blog post.",
                "new,test,blog");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/posts")
                .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("success", is(true))
                .body("message", equalTo("Blog post created successfully"))
                .body("data.title", equalTo("New Blog Post"))
                .body("data.content", equalTo("This is the content of a new blog post."))
                .body("data.tags", hasSize(3))
                .body("data.tags", hasItems("new", "test", "blog"))
                .body("data.author.username", equalTo("testuser"))
                .body("data.is_liked", is(false));
    }

    @Test
    @TestSecurity(user = "testuser", roles = "user")
    void testCreatePost_InvalidData() {
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                "", // Empty title
                "Valid content",
                "tags");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/posts")
                .then()
                .statusCode(400);
    }

    @Test
    void testCreatePost_Unauthorized() {
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                "New Blog Post",
                "This is the content of a new blog post.",
                "new,test,blog");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/posts")
                .then()
                .statusCode(401);
    }

    @Test
    @TestSecurity(user = "testuser", roles = "user")
    void testUpdatePost_Success() {
        UpdateBlogPostRequest request = new UpdateBlogPostRequest(
                "Updated Blog Post",
                "This is the updated content of the blog post.",
                "updated,test,blog");

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", testPost.id)
                .body(request)
                .when()
                .put("/api/posts/{id}")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("success", is(true))
                .body("message", equalTo("Blog post updated successfully"))
                .body("data.title", equalTo("Updated Blog Post"))
                .body("data.content", equalTo("This is the updated content of the blog post."))
                .body("data.tags", hasSize(3))
                .body("data.tags", hasItems("updated", "test", "blog"));
    }

    @Test
    @TestSecurity(user = "testuser", roles = "user")
    void testUpdatePost_NotFound() {
        UpdateBlogPostRequest request = new UpdateBlogPostRequest(
                "Updated Blog Post",
                "Updated content",
                "updated");

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 999L)
                .body(request)
                .when()
                .put("/api/posts/{id}")
                .then()
                .statusCode(404)
                .body("success", is(false))
                .body("message", equalTo("Post not found"));
    }

    @Test
    @TestSecurity(user = "otheruser", roles = "user")
    void testUpdatePost_Forbidden() {
        UpdateBlogPostRequest request = new UpdateBlogPostRequest(
                "Updated Blog Post",
                "Updated content",
                "updated");

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", testPost.id)
                .body(request)
                .when()
                .put("/api/posts/{id}")
                .then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", containsString("Only the author can edit this post"));
    }

    @Test
    void testUpdatePost_Unauthorized() {
        UpdateBlogPostRequest request = new UpdateBlogPostRequest(
                "Updated Blog Post",
                "Updated content",
                "updated");

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", testPost.id)
                .body(request)
                .when()
                .put("/api/posts/{id}")
                .then()
                .statusCode(401);
    }

    @Test
    @TestSecurity(user = "testuser", roles = "user")
    void testDeletePost_Success() {
        given()
                .pathParam("id", testPost.id)
                .when()
                .delete("/api/posts/{id}")
                .then()
                .statusCode(204);
    }

    @Test
    @TestSecurity(user = "testuser", roles = "user")
    void testDeletePost_NotFound() {
        given()
                .pathParam("id", 999L)
                .when()
                .delete("/api/posts/{id}")
                .then()
                .statusCode(404)
                .body("success", is(false))
                .body("message", equalTo("Post not found"));
    }

    @Test
    @TestSecurity(user = "otheruser", roles = "user")
    void testDeletePost_Forbidden() {
        given()
                .pathParam("id", testPost.id)
                .when()
                .delete("/api/posts/{id}")
                .then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", containsString("Only the author can delete this post"));
    }

    @Test
    void testDeletePost_Unauthorized() {
        given()
                .pathParam("id", testPost.id)
                .when()
                .delete("/api/posts/{id}")
                .then()
                .statusCode(401);
    }

    @Test
    @TestSecurity(user = "otheruser", roles = "user")
    void testUpdatePost_AuthorOwnershipValidation() {
        // Use the existing testPost which belongs to testUser
        UpdateBlogPostRequest request = new UpdateBlogPostRequest(
                "Updated by Other User",
                "This should fail",
                "unauthorized");

        // Try to update with otherUser (should fail because testPost belongs to
        // testUser)
        given()
                .contentType(ContentType.JSON)
                .pathParam("id", testPost.id)
                .body(request)
                .when()
                .put("/api/posts/{id}")
                .then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", containsString("Only the author can edit this post"));
    }

    @Test
    @TestSecurity(user = "otheruser", roles = "user")
    void testDeletePost_AuthorOwnershipValidation() {
        // Use the existing testPost which belongs to testUser
        // Try to delete with otherUser (should fail because testPost belongs to
        // testUser)
        given()
                .pathParam("id", testPost.id)
                .when()
                .delete("/api/posts/{id}")
                .then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", containsString("Only the author can delete this post"));
    }
}