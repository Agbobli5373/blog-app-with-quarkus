package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import model.BlogPost;
import model.User;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class BlogPostService {

    @Transactional
    public BlogPost createPost(String title, String content, String tags, User author) {
        BlogPost post = new BlogPost();
        post.title = title;
        post.content = content;
        post.tags = tags;
        post.author = author;
        post.persist();
        return post;
    }

    public Optional<BlogPost> findById(Long id) {
        return Optional.ofNullable(BlogPost.findById(id));
    }

    public List<BlogPost> findAll() {
        return BlogPost.listAll();
    }

    public List<BlogPost> findRecentPosts(int page, int size) {
        return BlogPost.findRecentPosts(page, size);
    }

    public List<BlogPost> findByAuthor(User author) {
        return BlogPost.findByAuthor(author);
    }

    public List<BlogPost> searchPosts(String searchTerm) {
        return BlogPost.searchByTitleOrContent(searchTerm);
    }

    public List<BlogPost> findByTag(String tag) {
        return BlogPost.findByTag(tag);
    }

    @Transactional
    public BlogPost updatePost(Long id, String title, String content, String tags, User currentUser) {
        BlogPost post = BlogPost.find("SELECT p FROM BlogPost p JOIN FETCH p.author WHERE p.id = ?1", id).firstResult();
        if (post == null) {
            throw new IllegalArgumentException("Post not found");
        }

        // Check if current user is the author
        if (!post.author.id.equals(currentUser.id)) {
            throw new SecurityException("Only the author can edit this post");
        }

        post.title = title;
        post.content = content;
        post.tags = tags;

        // Force initialization of lazy collections to avoid lazy loading issues
        if (post.likes != null) {
            post.likes.size(); // This forces initialization
        }
        if (post.comments != null) {
            post.comments.size(); // This forces initialization
        }

        return post;
    }

    @Transactional
    public void deletePost(Long id, User currentUser) {
        BlogPost post = BlogPost.find("SELECT p FROM BlogPost p JOIN FETCH p.author WHERE p.id = ?1", id).firstResult();
        if (post == null) {
            throw new IllegalArgumentException("Post not found");
        }

        // Check if current user is the author
        if (!post.author.id.equals(currentUser.id)) {
            throw new SecurityException("Only the author can delete this post");
        }

        post.delete();
    }

    public long countPostsByAuthor(User author) {
        return BlogPost.countByAuthor(author);
    }

    public boolean canUserEditPost(Long postId, User user) {
        BlogPost post = BlogPost.findById(postId);
        return post != null && post.author.id.equals(user.id);
    }
}