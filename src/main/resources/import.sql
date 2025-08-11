-- Insert test users (password for all users is "password")
INSERT INTO users (id, username, email, passwordHash, createdAt, updatedAt) VALUES 
(1, 'john_doe', 'john@example.com', '$2a$10$O2w5zmr8QH2aKj7gfIzoYO12koKPYKSmVq1h1aUlGKWHyPPT5e4y2', '2024-01-01 10:00:00', '2024-01-01 10:00:00'),
(2, 'jane_smith', 'jane@example.com', '$2a$10$O2w5zmr8QH2aKj7gfIzoYO12koKPYKSmVq1h1aUlGKWHyPPT5e4y2', '2024-01-02 11:00:00', '2024-01-02 11:00:00'),
(3, 'bob_wilson', 'bob@example.com', '$2a$10$O2w5zmr8QH2aKj7gfIzoYO12koKPYKSmVq1h1aUlGKWHyPPT5e4y2', '2024-01-03 12:00:00', '2024-01-03 12:00:00');

-- Insert test blog posts
INSERT INTO blog_posts (id, title, content, tags, author_id, createdAt, updatedAt) VALUES 
(1, 'Getting Started with Quarkus', 'Quarkus is a fantastic framework for building modern Java applications. In this post, we will explore the basics of setting up a Quarkus project and creating your first REST endpoint.', 'java,quarkus,tutorial', 1, '2024-01-05 09:00:00', '2024-01-05 09:00:00'),
(2, 'Understanding Reactive Programming', 'Reactive programming is becoming increasingly important in modern software development. This post covers the fundamentals of reactive streams and how to implement them in Java.', 'java,reactive,programming', 2, '2024-01-06 14:30:00', '2024-01-06 14:30:00'),
(3, 'Database Design Best Practices', 'Good database design is crucial for application performance and maintainability. Here are some key principles to follow when designing your database schema.', 'database,design,best-practices', 1, '2024-01-07 16:45:00', '2024-01-07 16:45:00'),
(4, 'Introduction to Microservices', 'Microservices architecture has revolutionized how we build and deploy applications. This post introduces the core concepts and benefits of microservices.', 'microservices,architecture,cloud', 3, '2024-01-08 10:15:00', '2024-01-08 10:15:00'),
(5, 'Modern Web Development with JavaScript', 'JavaScript continues to evolve with new features and frameworks. Let''s explore the latest trends in modern web development.', 'javascript,web,frontend', 2, '2024-01-09 13:20:00', '2024-01-09 13:20:00');

-- Insert test comments
INSERT INTO comments (id, content, user_id, post_id, createdAt, updatedAt) VALUES 
(1, 'Great introduction to Quarkus! Very helpful for beginners.', 2, 1, '2024-01-05 10:30:00', '2024-01-05 10:30:00'),
(2, 'Thanks for sharing this. I''ve been looking for a good Quarkus tutorial.', 3, 1, '2024-01-05 11:15:00', '2024-01-05 11:15:00'),
(3, 'Reactive programming can be tricky at first, but this explanation makes it clearer.', 1, 2, '2024-01-06 15:45:00', '2024-01-06 15:45:00'),
(4, 'Could you provide more examples of reactive streams in action?', 3, 2, '2024-01-06 16:20:00', '2024-01-06 16:20:00'),
(5, 'Database design is often overlooked. These tips are gold!', 2, 3, '2024-01-07 17:30:00', '2024-01-07 17:30:00'),
(6, 'Microservices are powerful but come with their own challenges.', 1, 4, '2024-01-08 11:00:00', '2024-01-08 11:00:00'),
(7, 'JavaScript ecosystem moves so fast, it''s hard to keep up!', 1, 5, '2024-01-09 14:10:00', '2024-01-09 14:10:00'),
(8, 'What are your thoughts on the latest JavaScript frameworks?', 3, 5, '2024-01-09 15:30:00', '2024-01-09 15:30:00');

-- Insert test likes
INSERT INTO likes (id, user_id, post_id, createdAt) VALUES 
(1, 2, 1, '2024-01-05 10:00:00'),
(2, 3, 1, '2024-01-05 11:00:00'),
(3, 1, 2, '2024-01-06 15:00:00'),
(4, 3, 2, '2024-01-06 16:00:00'),
(5, 2, 3, '2024-01-07 17:00:00'),
(6, 3, 3, '2024-01-07 18:00:00'),
(7, 1, 4, '2024-01-08 10:30:00'),
(8, 2, 4, '2024-01-08 11:30:00'),
(9, 1, 5, '2024-01-09 13:45:00'),
(10, 3, 5, '2024-01-09 14:45:00');

-- Set sequence values for H2 database
ALTER SEQUENCE users_seq RESTART WITH 4;
ALTER SEQUENCE blog_posts_seq RESTART WITH 6;
ALTER SEQUENCE comments_seq RESTART WITH 9;
ALTER SEQUENCE likes_seq RESTART WITH 11;