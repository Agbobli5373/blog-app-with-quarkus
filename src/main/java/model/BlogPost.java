package model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.panache.common.Page;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "blog_posts")
public class BlogPost extends PanacheEntity {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    @Column(nullable = false)
    public String title;

    @NotBlank(message = "Content is required")
    @Column(columnDefinition = "TEXT", nullable = false)
    public String content;

    @Column(length = 500)
    public String tags; // Comma-separated tags

    @Column(nullable = false)
    public LocalDateTime createdAt;

    @Column(nullable = false)
    public LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    public User author;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    public List<Comment> comments;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    public List<Like> likes;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Custom finder methods
    public static List<BlogPost> findByAuthor(User author) {
        return list("author", author);
    }

    public static List<BlogPost> findByAuthorId(Long authorId) {
        return list("author.id", authorId);
    }

    public static List<BlogPost> findRecentPosts(int page, int size) {
        return find("ORDER BY createdAt DESC")
                .page(Page.of(page, size))
                .list();
    }

    public static List<BlogPost> searchByTitleOrContent(String searchTerm) {
        return list("LOWER(title) LIKE LOWER(?1) OR LOWER(content) LIKE LOWER(?1)",
                "%" + searchTerm + "%");
    }

    public static List<BlogPost> findByTag(String tag) {
        return list("LOWER(tags) LIKE LOWER(?1)", "%" + tag + "%");
    }

    public static long countByAuthor(User author) {
        return count("author", author);
    }

    // Helper method to get like count
    public long getLikeCount() {
        return likes != null ? likes.size() : 0;
    }

    // Helper method to get comment count
    public long getCommentCount() {
        return comments != null ? comments.size() : 0;
    }

    // Helper method to check if user has liked this post
    public boolean isLikedByUser(User user) {
        if (user == null || likes == null) {
            return false;
        }
        return likes.stream().anyMatch(like -> like.user.id.equals(user.id));
    }
}