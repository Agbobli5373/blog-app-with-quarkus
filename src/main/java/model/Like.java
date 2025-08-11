package model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "likes", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "post_id" }))
public class Like extends PanacheEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    public User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    public BlogPost post;

    @Column(nullable = false)
    public LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // Custom finder methods
    public static Like findByUserAndPost(User user, BlogPost post) {
        return find("user = ?1 AND post = ?2", user, post).firstResult();
    }

    public static Like findByUserIdAndPostId(Long userId, Long postId) {
        return find("user.id = ?1 AND post.id = ?2", userId, postId).firstResult();
    }

    public static List<Like> findByPost(BlogPost post) {
        return list("post", post);
    }

    public static List<Like> findByUser(User user) {
        return list("user ORDER BY createdAt DESC", user);
    }

    public static long countByPost(BlogPost post) {
        return count("post", post);
    }

    public static long countByUser(User user) {
        return count("user", user);
    }

    public static boolean existsByUserAndPost(User user, BlogPost post) {
        return count("user = ?1 AND post = ?2", user, post) > 0;
    }

    public static boolean existsByUserIdAndPostId(Long userId, Long postId) {
        return count("user.id = ?1 AND post.id = ?2", userId, postId) > 0;
    }

    // Helper method to toggle like
    public static boolean toggleLike(User user, BlogPost post) {
        Like existingLike = findByUserAndPost(user, post);
        if (existingLike != null) {
            existingLike.delete();
            return false; // Like removed
        } else {
            Like newLike = new Like();
            newLike.user = user;
            newLike.post = post;
            newLike.persist();
            return true; // Like added
        }
    }
}