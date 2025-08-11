package config;

import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.info.Contact;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.info.License;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.eclipse.microprofile.openapi.annotations.servers.Server;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.ws.rs.core.Application;

/**
 * OpenAPI configuration for the Modern Blog API
 */
@OpenAPIDefinition(info = @Info(title = "Modern Blog API", version = "1.0.0", description = "A comprehensive REST API for a modern blog application with user authentication, "
                +
                "blog post management, and social interactions. Built with Quarkus framework.", contact = @Contact(name = "Blog App Support", email = "support@blog-app.com"), license = @License(name = "MIT", url = "https://opensource.org/licenses/MIT")), servers = {
                                @Server(url = "http://localhost:8080", description = "Development server"),
                                @Server(url = "https://api.blog-app.com", description = "Production server")
                }, tags = {
                                @Tag(name = "Authentication", description = "User authentication and authorization endpoints"),
                                @Tag(name = "Blog Posts", description = "Blog post management operations"),
                                @Tag(name = "Users", description = "User profile management operations"),
                                @Tag(name = "Comments", description = "Comment management operations"),
                                @Tag(name = "Social", description = "Social interaction features (likes, follows)")
                })
@SecurityScheme(securitySchemeName = "jwt", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT", description = "JWT Bearer token for API authentication. "
                +
                "Obtain a token by calling the /api/auth/login endpoint.")
public class OpenApiConfig extends Application {
}