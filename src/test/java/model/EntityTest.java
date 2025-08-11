package model;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class EntityTest {

    @Inject
    EntityManager entityManager;

    @Test
    @Transactional
    public void testUserEntity() {
        // Test that users are loaded from import.sql
        User user = User.findByUsername("john_doe");
        assertNotNull(user);
        assertEquals("john@example.com", user.email);
        assertNotNull(user.createdAt);
        assertNotNull(user.updatedAt);
    }

    @Test
    @Transactional
    public void testBlogPostEntity() {
        // Test that blog posts are loaded and relationships work
        BlogPost post = BlogPost.findById(1L);
        assertNotNull(post);
        assertEquals("Getting Started with Quarkus", post.title);
        assertNotNull(post.author);
        assertEquals("john_doe", post.author.username);
        assertTrue(post.getLikeCount() > 0);
        assertTrue(post.getCommentCount() > 0);
    }

    @Test
    @Transactional
    public void testCommentEntity() {
        // Test comment relationships
        Comment comment = Comment.findById(1L);
        assertNotNull(comment);
        assertNotNull(comment.user);
        assertNotNull(comment.post);
        assertEquals("jane_smith", comment.user.username);
        assertEquals("Getting Started with Quarkus", comment.post.title);
    }

    @Test
    @Transactional
    public void testLikeEntity() {
        // Test like relationships and toggle functionality
        User user = User.findByUsername("john_doe");
        BlogPost post = BlogPost.findById(2L);

        assertNotNull(user);
        assertNotNull(post);

        // Check if like exists
        boolean likeExists = Like.existsByUserAndPost(user, post);
        assertTrue(likeExists);

        // Test like count
        long likeCount = Like.countByPost(post);
        assertTrue(likeCount > 0);
    }

    @Test
    @Transactional
    public void testEntityRelationships() {
        // Test that all relationships are properly loaded
        User user = User.findByUsername("john_doe");
        assertNotNull(user);

        // User should have posts
        assertTrue(user.posts.size() > 0);

        // User should have comments
        assertTrue(user.comments.size() > 0);

        // User should have likes
        assertTrue(user.likes.size() > 0);
    }

    @Test
    @Transactional
    public void testCustomFinderMethods() {
        // Test User finder methods
        assertTrue(User.existsByUsername("john_doe"));
        assertTrue(User.existsByEmail("john@example.com"));
        assertFalse(User.existsByUsername("nonexistent"));

        // Test BlogPost finder methods
        User author = User.findByUsername("john_doe");
        var authorPosts = BlogPost.findByAuthor(author);
        assertTrue(authorPosts.size() > 0);

        // Test search functionality
        var searchResults = BlogPost.searchByTitleOrContent("Quarkus");
        assertTrue(searchResults.size() > 0);

        // Test tag filtering
        var taggedPosts = BlogPost.findByTag("java");
        assertTrue(taggedPosts.size() > 0);
    }
}