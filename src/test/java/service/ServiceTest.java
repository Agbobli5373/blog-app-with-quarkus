package service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.User;
import model.BlogPost;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class ServiceTest {

    @Inject
    UserService userService;

    @Inject
    BlogPostService blogPostService;

    @Test
    @Transactional
    public void testUserService() {
        // Test finding existing user
        var user = userService.findByUsername("john_doe");
        assertTrue(user.isPresent());
        assertEquals("john@example.com", user.get().email);

        // Test user creation validation
        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser("john_doe", "new@example.com", "hashedpassword");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser("newuser", "john@example.com", "hashedpassword");
        });
    }

    @Test
    @Transactional
    public void testBlogPostService() {
        // Get existing user
        User author = userService.findByUsername("john_doe").orElseThrow();

        // Test finding posts by author
        var authorPosts = blogPostService.findByAuthor(author);
        assertTrue(authorPosts.size() > 0);

        // Test search functionality
        var searchResults = blogPostService.searchPosts("Quarkus");
        assertTrue(searchResults.size() > 0);

        // Test tag filtering
        var taggedPosts = blogPostService.findByTag("java");
        assertTrue(taggedPosts.size() > 0);

        // Test post count
        long postCount = blogPostService.countPostsByAuthor(author);
        assertTrue(postCount > 0);
    }

    @Test
    @Transactional
    public void testBlogPostAuthorization() {
        User author = userService.findByUsername("john_doe").orElseThrow();
        User otherUser = userService.findByUsername("jane_smith").orElseThrow();

        // Find a post by john_doe
        var authorPosts = blogPostService.findByAuthor(author);
        assertFalse(authorPosts.isEmpty());
        BlogPost post = authorPosts.get(0);

        // Test that author can edit their own post
        assertTrue(blogPostService.canUserEditPost(post.id, author));

        // Test that other users cannot edit the post
        assertFalse(blogPostService.canUserEditPost(post.id, otherUser));

        // Test unauthorized update attempt
        assertThrows(SecurityException.class, () -> {
            blogPostService.updatePost(post.id, "New Title", "New Content", "new,tags", otherUser);
        });

        // Test unauthorized delete attempt
        assertThrows(SecurityException.class, () -> {
            blogPostService.deletePost(post.id, otherUser);
        });
    }
}