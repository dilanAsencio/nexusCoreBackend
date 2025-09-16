# NexusCore Académico - Public API Implementation

## Overview

This document describes the implementation of the public API for NexusCore Académico's home content, specifically the news articles system that allows visitors to access information without authentication.

## Implementation Summary

### ✅ Completed Components

#### 1. Database Layer
- **NewsArticle Entity** (`src/main/java/com/nexuscore/publiccontent/model/NewsArticle.java`)
  - Complete JPA entity with all required fields
  - JSONB support for tags
  - Automatic slug generation
  - Business logic methods for validation and display
  - Proper indexing for performance

- **Database Migration** (`src/main/resources/db/migration/V17__create_news_articles_table.sql`)
  - Creates `news_articles` table in public schema
  - Includes all necessary indexes for performance
  - Sample data for testing
  - Proper constraints and triggers

#### 2. Repository Layer
- **NewsArticleRepository** (`src/main/java/com/nexuscore/publiccontent/repository/NewsArticleRepository.java`)
  - Comprehensive query methods for public content
  - Search and filtering capabilities
  - Analytics and statistics queries
  - Admin operations support

#### 3. Service Layer
- **NewsService** (`src/main/java/com/nexuscore/publiccontent/service/NewsService.java`)
  - Public content management
  - Caching integration with Redis
  - Business logic and validation
  - Analytics tracking

#### 4. API Layer
- **PublicNewsController** (`src/main/java/com/nexuscore/publiccontent/controller/PublicNewsController.java`)
  - RESTful endpoints for public access
  - Proper HTTP caching headers
  - Swagger/OpenAPI documentation
  - Error handling

#### 5. DTOs
- **NewsArticleResponseDto** - For list views
- **NewsArticleDetailDto** - For individual article views
- **NewsSearchRequestDto** - For search operations

#### 6. Configuration
- **RedisConfig** - Caching configuration with appropriate TTL values
- **RateLimitConfig** - Rate limiting constants
- **PublicApiWebConfig** - CORS and interceptor configuration
- **RateLimitInterceptor** - Simple in-memory rate limiting

## API Endpoints

### Public News Endpoints

| Method | Endpoint | Description | Rate Limit |
|--------|----------|-------------|------------|
| GET | `/api/public/news` | Get published articles (paginated) | 100/min |
| GET | `/api/public/news/featured` | Get featured articles | 100/min |
| GET | `/api/public/news/recent` | Get recent articles | 100/min |
| GET | `/api/public/news/popular` | Get most viewed articles | 100/min |
| GET | `/api/public/news/{slug}` | Get article by slug | 200/min |
| POST | `/api/public/news/search` | Search articles | 50/min |
| GET | `/api/public/news/tags` | Get available tags | 100/min |
| GET | `/api/public/news/authors` | Get available authors | 100/min |

### Example Requests

#### Get Published Articles
```bash
GET /api/public/news?page=0&size=20
```

#### Get Featured Articles
```bash
GET /api/public/news/featured?limit=5
```

#### Search Articles
```bash
POST /api/public/news/search
Content-Type: application/json

{
  "search": "funcionalidades",
  "page": 0,
  "size": 10
}
```

#### Get Article by Slug
```bash
GET /api/public/news/bienvenidos-nexuscore-academico
```

## Features Implemented

### ✅ Core Features
- [x] Public news article listing with pagination
- [x] Featured articles for homepage
- [x] Recent articles display
- [x] Most viewed articles (popular content)
- [x] Individual article viewing by slug
- [x] Full-text search functionality
- [x] Tag-based filtering
- [x] Author-based filtering
- [x] View count tracking and analytics

### ✅ Performance & Security
- [x] Redis caching with appropriate TTL values
- [x] Rate limiting (100 req/min for general, 50 for search, 200 for views)
- [x] CORS configuration for public access
- [x] HTTP caching headers (Cache-Control, ETag)
- [x] Input validation and sanitization

### ✅ Developer Experience
- [x] Complete Swagger/OpenAPI documentation
- [x] Comprehensive error handling
- [x] Structured API responses
- [x] Detailed logging
- [x] Sample data for testing

## Caching Strategy

| Cache Key | TTL | Description |
|-----------|-----|-------------|
| `published-news` | 15 minutes | Published articles list |
| `featured-news` | 1 hour | Featured articles |
| `recent-news` | 5 minutes | Recent articles |
| `popular-news` | 30 minutes | Most viewed articles |
| `news-tags` | 1 hour | Available tags |
| `news-authors` | 1 hour | Available authors |

## Rate Limiting

- **General API**: 100 requests per minute per IP
- **Search API**: 50 requests per minute per IP
- **Article Views**: 200 requests per minute per IP
- **Burst Protection**: 20 requests per 10 seconds per IP

## Database Schema

The `news_articles` table includes:
- `id` (UUID, Primary Key)
- `title` (VARCHAR 200, Required)
- `content` (TEXT, Required)
- `summary` (TEXT, Optional)
- `featured_image_url` (VARCHAR 500, Optional)
- `author` (VARCHAR 100, Optional)
- `is_featured` (BOOLEAN, Default: false)
- `is_published` (BOOLEAN, Default: false)
- `published_at` (TIMESTAMP, Auto-set on publish)
- `slug` (VARCHAR 200, Unique, Auto-generated)
- `view_count` (INTEGER, Default: 0)
- `is_active` (BOOLEAN, Default: true)
- `tags` (JSONB, Default: [])
- `created_at` (TIMESTAMP, Auto-generated)
- `updated_at` (TIMESTAMP, Auto-updated)

## Testing

The implementation includes sample data for testing:
- 5 sample news articles with different statuses
- Various tags and authors
- Different publication dates for testing sorting

## Next Steps

To complete the full public API implementation, consider adding:

1. **Additional Entities**:
   - Testimonials
   - System Configurations
   - Public Analytics

2. **Enhanced Features**:
   - Full-text search with PostgreSQL
   - Advanced filtering options
   - RSS feed generation
   - Social media sharing

3. **Monitoring**:
   - Application metrics
   - Performance monitoring
   - Error tracking

## Dependencies Added

- `spring-boot-starter-data-redis` - For caching
- `hypersistence-utils-hibernate-62` - For JSONB support

## Configuration

Ensure Redis is running and configured in `application.yml`:
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      timeout: 2000ms
```

## Usage

1. Start the application with Redis running
2. The database migration will create the table and sample data
3. Access the API at `http://localhost:8080/api/public/news`
4. View Swagger documentation at `http://localhost:8080/swagger-ui.html`

The public API is now ready for frontend integration and can handle the requirements specified in the user story NCA-ADM-BE-001.
