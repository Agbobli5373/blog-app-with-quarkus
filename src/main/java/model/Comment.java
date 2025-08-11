package model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "comments")
public class Comment extends PanacheEntity {

    @NotBlank(message = "Comment content is required")
    @Size(max = 1000, message = "Comment must not exceed 1000 characters")
    @Column(columnDefinition = "TEXT", nullable = false)
    public String content;

    @Column(nullable = false)
    public LocalDateTime createdAt;

    @Column(nullable = false)
    public LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    public User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    public BlogPost post;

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
    public static List<Comment> findByPost(BlogPost post) {
        return list("post ORDER BY createdAt ASC", post);
    }

    public static List<Comment> findByPostId(Long postId) {
        return list("post.id ORDER BY createdAt ASC", postId);
    }

    public static List<Comment> findByUser(User user) {
        return list("user ORDER BY createdAt DESC", user);
    }

    public static List<Comment> findByUserId(Long userId) {
        return list("user.id ORDER BY createdAt DESC", userId);
    }

    public static long countByPost(BlogPost post) {
        return count("post", post);
    }

    public static long countByUser(User user) {
        return count("user", user);
    }

    // Helper method to check if user can edit/delete this comment
    public boolean canBeEditedBy(User user) {
        return user != null && (user.id.equals(this.user.id) || user.id.equals(this.post.author.id));
    }
}