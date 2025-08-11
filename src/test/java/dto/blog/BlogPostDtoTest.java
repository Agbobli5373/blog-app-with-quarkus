package dto.blog;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import model.BlogPost;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class BlogPostDtoTest {

    @Inject
    Validator validator;

    private User testUser;
    private BlogPost testPost;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.id = 1L;
        testUser.username = "testuser";
        testUser.email = "test@example.com";

        testPost = new BlogPost();
        testPost.id = 1L;
        testPost.title = "Test Blog Post";
        testPost.content = "This is a test blog post content that is long enough to test preview functionality.";
        testPost.tags = "test,java,programming";
        testPost.createdAt = LocalDateTime.now();
        testPost.updatedAt = LocalDateTime.now();
        testPost.author = testUser;
    }

    @Test
    void testCreateBlogPostRequest_ValidData() {
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                "Valid Title",
                "Valid content for the blog post",
                "tag1,tag2");

        Set<ConstraintViolation<CreateBlogPostRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testCreateBlogPostRequest_BlankTitle() {
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                "",
                "Valid content",
                "tag1,tag2");

        Set<ConstraintViolation<CreateBlogPostRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertTrue(violations.iterator().next().getMessage().contains("Title is required"));
    }

    @Test
    void testCreateBlogPostRequest_NullTitle() {
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                null,
                "Valid content",
                "tag1,tag2");

        Set<ConstraintViolation<CreateBlogPostRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertTrue(violations.iterator().next().getMessage().contains("Title is required"));
    }

    @Test
    void testCreateBlogPostRequest_TitleTooLong() {
        String longTitle = "a".repeat(201);
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                longTitle,
                "Valid content",
                "tag1,tag2");

        Set<ConstraintViolation<CreateBlogPostRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertTrue(violations.iterator().next().getMessage().contains("Title must not exceed 200 characters"));
    }

    @Test
    void testCreateBlogPostRequest_BlankContent() {
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                "Valid Title",
                "",
                "tag1,tag2");

        Set<ConstraintViolation<CreateBlogPostRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertTrue(violations.iterator().next().getMessage().contains("Content is required"));
    }

    @Test
    void testCreateBlogPostRequest_TagsTooLong() {
        String longTags = "a".repeat(501);
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                "Valid Title",
                "Valid content",
                longTags);

        Set<ConstraintViolation<CreateBlogPostRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertTrue(violations.iterator().next().getMessage().contains("Tags must not exceed 500 characters"));
    }

    @Test
    void testCreateBlogPostRequest_NullTags() {
        CreateBlogPostRequest request = new CreateBlogPostRequest(
                "Valid Title",
                "Valid content",
                null);

        Set<ConstraintViolation<CreateBlogPostRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty()); // Tags are optional
    }

    @Test
    void testUpdateBlogPostRequest_ValidData() {
        UpdateBlogPostRequest request = new UpdateBlogPostRequest(
                "Updated Title",
                "Updated content for the blog post",
                "updated,tag1,tag2");

        Set<ConstraintViolation<UpdateBlogPostRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testUpdateBlogPostRequest_BlankTitle() {
        UpdateBlogPostRequest request = new UpdateBlogPostRequest(
                "",
                "Valid content",
                "tag1,tag2");

        Set<ConstraintViolation<UpdateBlogPostRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertTrue(violations.iterator().next().getMessage().contains("Title is required"));
    }

    @Test
    void testBlogPostResponse_FromBlogPost() {
        BlogPostResponse response = BlogPostResponse.from(testPost);

        assertEquals(testPost.id, response.id());
        assertEquals(testPost.title, response.title());
        assertEquals(testPost.content, response.content());
        assertEquals(3, response.tags().size());
        assertTrue(response.tags().contains("test"));
        assertTrue(response.tags().contains("java"));
        assertTrue(response.tags().contains("programming"));
        assertEquals(testPost.createdAt, response.createdAt());
        assertEquals(testPost.updatedAt, response.updatedAt());
        assertEquals(testUser.id, response.author().id());
        assertEquals(testUser.username, response.author().username());
        assertEquals(testUser.email, response.author().email());
        assertNull(response.isLiked()); // No user context provided
    }

    @Test
    void testBlogPostResponse_FromBlogPostWithLikeStatus() {
        BlogPostResponse response = BlogPostResponse.from(testPost, true);

        assertEquals(testPost.id, response.id());
        assertEquals(testPost.title, response.title());
        assertTrue(response.isLiked());
    }

    @Test
    void testBlogPostResponse_EmptyTags() {
        testPost.tags = "";
        BlogPostResponse response = BlogPostResponse.from(testPost);

        assertTrue(response.tags().isEmpty());
    }

    @Test
    void testBlogPostResponse_NullTags() {
        testPost.tags = null;
        BlogPostResponse response = BlogPostResponse.from(testPost);

        assertTrue(response.tags().isEmpty());
    }

    @Test
    void testBlogPostResponse_TagsWithSpaces() {
        testPost.tags = " test , java , programming ";
        BlogPostResponse response = BlogPostResponse.from(testPost);

        assertEquals(3, response.tags().size());
        assertTrue(response.tags().contains("test"));
        assertTrue(response.tags().contains("java"));
        assertTrue(response.tags().contains("programming"));
    }

    @Test
    void testBlogPostSummaryResponse_FromBlogPost() {
        BlogPostSummaryResponse response = BlogPostSummaryResponse.from(testPost);

        assertEquals(testPost.id, response.id());
        assertEquals(testPost.title, response.title());
        assertEquals(testPost.content, response.preview()); // Content is short enough
        assertEquals(3, response.tags().size());
        assertEquals(testPost.createdAt, response.createdAt());
        assertEquals(testPost.updatedAt, response.updatedAt());
        assertEquals(testUser.id, response.author().id());
        assertNull(response.isLiked());
    }

    @Test
    void testBlogPostSummaryResponse_LongContentPreview() {
        testPost.content = "a".repeat(250);
        BlogPostSummaryResponse response = BlogPostSummaryResponse.from(testPost);

        assertEquals(203, response.preview().length()); // 200 chars + "..."
        assertTrue(response.preview().endsWith("..."));
    }

    @Test
    void testPaginationInfo_Creation() {
        PaginatedBlogPostResponse.PaginationInfo pagination = PaginatedBlogPostResponse.PaginationInfo.of(0, 10, 25);

        assertEquals(0, pagination.page());
        assertEquals(10, pagination.size());
        assertEquals(25, pagination.total());
        assertEquals(3, pagination.totalPages());
        assertTrue(pagination.hasNext());
        assertFalse(pagination.hasPrevious());
    }

    @Test
    void testPaginationInfo_LastPage() {
        PaginatedBlogPostResponse.PaginationInfo pagination = PaginatedBlogPostResponse.PaginationInfo.of(2, 10, 25);

        assertEquals(2, pagination.page());
        assertEquals(10, pagination.size());
        assertEquals(25, pagination.total());
        assertEquals(3, pagination.totalPages());
        assertFalse(pagination.hasNext());
        assertTrue(pagination.hasPrevious());
    }

    @Test
    void testPaginationInfo_ExactPages() {
        PaginatedBlogPostResponse.PaginationInfo pagination = PaginatedBlogPostResponse.PaginationInfo.of(1, 10, 20);

        assertEquals(1, pagination.page());
        assertEquals(10, pagination.size());
        assertEquals(20, pagination.total());
        assertEquals(2, pagination.totalPages());
        assertFalse(pagination.hasNext());
        assertTrue(pagination.hasPrevious());
    }

    @Test
    void testPaginationInfo_EmptyResults() {
        PaginatedBlogPostResponse.PaginationInfo pagination = PaginatedBlogPostResponse.PaginationInfo.of(0, 10, 0);

        assertEquals(0, pagination.page());
        assertEquals(10, pagination.size());
        assertEquals(0, pagination.total());
        assertEquals(0, pagination.totalPages());
        assertFalse(pagination.hasNext());
        assertFalse(pagination.hasPrevious());
    }
}