package com.nexuscore.publiccontent.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entity representing a News Article in the public content system.
 * Maps the 'news_articles' table in the public schema.
 * 
 * This entity is used for system-wide news and articles that are accessible
 * without authentication through the public API endpoints.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Entity
@Table(name = "news_articles", schema = "public",
    indexes = {
        @Index(name = "idx_news_published_date", columnList = "is_published, published_at"),
        @Index(name = "idx_news_featured", columnList = "is_featured"),
        @Index(name = "idx_news_slug", columnList = "slug", unique = true),
        @Index(name = "idx_news_view_count", columnList = "view_count"),
        @Index(name = "idx_news_published_featured_date", 
               columnList = "is_published, is_featured, published_at")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class NewsArticle {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @NotBlank(message = "Content is required")
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Size(max = 500, message = "Summary must not exceed 500 characters")
    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Size(max = 500, message = "Featured image URL must not exceed 500 characters")
    @Column(name = "featured_image_url", length = 500)
    private String featuredImageUrl;

    @Size(max = 100, message = "Author name must not exceed 100 characters")
    @Column(name = "author", length = 100)
    private String author;

    @Column(name = "is_featured", nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "is_published", nullable = false)
    @Builder.Default
    private Boolean isPublished = false;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Size(max = 200, message = "Slug must not exceed 200 characters")
    @Pattern(regexp = "^[a-z0-9-]+$", message = "Slug must contain only lowercase letters, numbers, and hyphens")
    @Column(name = "slug", length = 200, unique = true)
    private String slug;

    @Min(value = 0, message = "View count cannot be negative")
    @Column(name = "view_count", nullable = false)
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /*
     * LIFECYCLE METHODS
     */
    @PrePersist
    private void prePersist() {
        // Generate slug automatically if not exists
        if (this.slug == null || this.slug.trim().isEmpty()) {
            this.slug = generateSlugFromTitle();
        }
        
        // Set published_at if publishing
        if (this.isPublished && this.publishedAt == null) {
            this.publishedAt = LocalDateTime.now();
        }
        
        // Clear published_at if unpublishing
        if (!this.isPublished) {
            this.publishedAt = null;
        }
    }

    @PreUpdate
    private void preUpdate() {
        // Update published_at only when status changes
        if (this.isPublished && this.publishedAt == null) {
            this.publishedAt = LocalDateTime.now();
        } else if (!this.isPublished) {
            this.publishedAt = null;
        }
    }

    /*
     * BUSINESS METHODS
     */
    /**
     * Verifies if the article is publicly visible (published and active)
     * 
     * @return true if the article is publicly visible
     */
    @JsonIgnore
    public boolean isPubliclyVisible() {
        return Boolean.TRUE.equals(this.isPublished) && 
               Boolean.TRUE.equals(this.isActive);
    }

    /**
     * Increments the view count for analytics
     */
    public void incrementViewCount() {
        this.viewCount = (this.viewCount == null ? 0 : this.viewCount) + 1;
    }

    /**
     * Verifies if the article is featured and published
     * 
     * @return true if the article is featured and published
     */
    @JsonIgnore
    public boolean isFeaturedAndPublished() {
        return Boolean.TRUE.equals(this.isFeatured) && 
               Boolean.TRUE.equals(this.isPublished) && 
               Boolean.TRUE.equals(this.isActive);
    }

    /**
     * Gets the display summary or generates one from content
     * 
     * @return Summary text for display
     */
    @JsonIgnore
    public String getDisplaySummary() {
        if (this.summary != null && !this.summary.trim().isEmpty()) {
            return this.summary;
        }
        
        // Generate automatic summary from first 150 characters
        if (this.content != null && this.content.length() > 150) {
            return this.content.substring(0, 150) + "...";
        }
        
        return this.content;
    }

    /**
     * Gets content suitable for list views (excludes full content)
     * 
     * @return Content summary for list displays
     */
    @JsonIgnore
    public String getContentForList() {
        return getDisplaySummary();
    }

    /*
     * TAG MANAGEMENT METHODS
     */
    /**
     * Adds a tag to the article
     * 
     * @param tag The tag to add
     */
    public void addTag(String tag) {
        if (this.tags == null) {
            this.tags = new ArrayList<>();
        }
        if (tag != null && !tag.trim().isEmpty() && !this.tags.contains(tag)) {
            this.tags.add(tag);
        }
    }

    /**
     * Removes a tag from the article
     * 
     * @param tag The tag to remove
     */
    public void removeTag(String tag) {
        if (this.tags != null) {
            this.tags.remove(tag);
        }
    }

    /**
     * Checks if the article has a specific tag
     * 
     * @param tag The tag to check
     * @return true if the article has the tag
     */
    @JsonIgnore
    public boolean hasTag(String tag) {
        return this.tags != null && this.tags.contains(tag);
    }

    /**
     * Gets the number of tags
     * 
     * @return Number of tags
     */
    @JsonIgnore
    public int getTagCount() {
        return this.tags != null ? this.tags.size() : 0;
    }

    /*
     * UTILITY METHODS
     */
    /**
     * Generates a URL-friendly slug from the title
     * 
     * @return Generated slug
     */
    private String generateSlugFromTitle() {
        if (this.title == null) return null;
        
        return this.title.toLowerCase()
            .trim()
            .replaceAll("[^a-z0-9\\s-]", "")  // Only letters, numbers, spaces and hyphens
            .replaceAll("\\s+", "-")          // Spaces to hyphens
            .replaceAll("-+", "-")            // Multiple hyphens to one
            .replaceAll("^-|-$", "");         // Remove hyphens at start/end
    }

    /**
     * Checks if the article has all required fields for publication
     * 
     * @return true if the article is ready for publication
     */
    @JsonIgnore
    public boolean isReadyForPublication() {
        return this.title != null && !this.title.trim().isEmpty() &&
               this.content != null && !this.content.trim().isEmpty() &&
               this.slug != null && !this.slug.trim().isEmpty();
    }

    /**
     * Gets the reading time estimate in minutes
     * 
     * @return Estimated reading time in minutes
     */
    @JsonIgnore
    public int getEstimatedReadingTime() {
        if (this.content == null) return 0;
        
        // Average reading speed: 200 words per minute
        int wordCount = this.content.split("\\s+").length;
        return Math.max(1, (int) Math.ceil(wordCount / 200.0));
    }

    /**
     * Checks if the article was published recently (within last 7 days)
     * 
     * @return true if published recently
     */
    @JsonIgnore
    public boolean isRecentlyPublished() {
        if (this.publishedAt == null) return false;
        
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        return this.publishedAt.isAfter(sevenDaysAgo);
    }

    /*
     * TO STRING AND SERIALIZATION
     */
    @Override
    public String toString() {
        return "NewsArticle{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", slug='" + slug + '\'' +
                ", isPublished=" + isPublished +
                ", isFeatured=" + isFeatured +
                ", publishedAt=" + publishedAt +
                ", viewCount=" + viewCount +
                '}';
    }
}
