# Microservices Migration Guide

This monolith is structured so that migration requires **real work** but has **no architectural surprises**.
Every pain point is marked with `MIGRATION NOTE:` in source code.

---

## Target Architecture

```
                        ┌─────────────┐
 Client ─────────────── │ API Gateway │ (Spring Cloud Gateway / Nginx)
                        └──────┬──────┘
              ┌────────────────┼────────────────────────┐
              ▼                ▼                        ▼
       ┌─────────────┐  ┌─────────────┐        ┌─────────────┐
       │ user-service│  │ post-service│        │ tag-service │
       └─────────────┘  └─────────────┘        └─────────────┘
              ▲                ▲
              │    ┌───────────┴─────────────┐
              │    ▼                         ▼
       ┌─────────────────┐       ┌──────────────────────┐
       │ comment-service │       │ notification-service  │
       └─────────────────┘       └──────────────────────┘
                                          ▲
                                   Message Broker
                              (Kafka / RabbitMQ events)
```

---

## Migration Steps (ordered by difficulty)

### Step 1 — Extract `tag-service` ✦ (easiest)

Tag has **zero** inbound service dependencies. Start here.

| What | Action |
|------|--------|
| `tag/` package | Move to new Spring Boot project `tag-service` |
| `TagRepository` | Stays in `tag-service` DB |
| `PostServiceImpl.resolveTags()` | Replace `TagRepository` inject with `TagServiceClient` (Feign) |
| `post_tags` FK to `tags` | Remove FK — store `tag_id` as plain column |

---

### Step 2 — Extract `user-service` ✦✦

User is referenced by Post, Comment, and Notification via JPA. This is the widest impact.

| What | Action |
|------|--------|
| `user/` package | Move to `user-service` |
| `UserService` interface | Implement `UserServiceClient` as Feign client in each consumer |
| `getUserEntityById()` | **Delete** from interface. Callers use `getUserById()` (returns `UserDTO`) |
| `Post.author` | Replace `@ManyToOne User` with `Long authorId` + `String authorUsername` snapshot |
| `Comment.author` | Same pattern |
| `Notification.recipient` | Replace `@ManyToOne User` with `Long recipientId` |
| JWT secret | Move to auth-service; expose JWKS endpoint; each service validates via public key |

---

### Step 3 — Extract `post-service` ✦✦

Post is referenced directly by `CommentServiceImpl` via `PostRepository`.

| What | Action |
|------|--------|
| `post/` package | Move to `post-service` |
| `Comment.post` | Replace `@ManyToOne Post` with `Long postId` |
| `CommentServiceImpl.postRepository` | **Remove**. Replace with `PostServiceClient.getPostById()` |
| `post-service` DB | Separate schema; remove FK to `users` and `tags` tables |
| `PostPublishedEvent` | Create event class; publish to message broker in `publishPost()` |

---

### Step 4 — Extract `notification-service` ✦✦

Currently called synchronously. Must become event-driven.

| What | Action |
|------|--------|
| `notification/` package | Move to `notification-service` |
| `NotificationServiceImpl.userService` | Remove — store `recipientId` (Long) directly |
| `PostServiceImpl` call to `notificationService` | **Remove**. Publish `PostPublishedEvent` to broker instead |
| `CommentServiceImpl` call to `notificationService` | **Remove**. Publish `CommentAddedEvent` to broker instead |
| `notification-service` | Add `@KafkaListener` (or `@RabbitListener`) for both events |
| Atomicity | Use Outbox Pattern or accept eventual consistency |

---

### Step 5 — Extract `comment-service` ✦✦

Last, because it depends on post-service and user-service being extractable first.

| What | Action |
|------|--------|
| `comment/` package | Move to `comment-service` |
| `comment-service` DB | Separate schema; `author_id` and `post_id` plain columns (no FK) |
| Comment → Post validation | Call `PostServiceClient.getPostById()` on comment creation |

---

## Key Decisions for Each Migration

### Auth
- **Simple**: Share JWT secret via env var — each service validates locally.
- **Better**: auth-service exposes `/validate` or JWKS endpoint; services use public key.

### Cross-service calls
- Use **Spring Cloud OpenFeign** (`@FeignClient`).
- Add **Resilience4j** circuit breakers on Feign clients.
- Add **@Retry** for transient failures.

### Database split
1. Run monolith pointing at shared DB (no change).
2. Add new empty DB per service.
3. Migrate data with a script (no dual-write needed here — bounded writes).
4. Update service to point at its own DB.
5. Drop cross-service FK constraints.

### Notification async
```java
// post-service: publish event
@Transactional
public PostDTO publishPost(...) {
    // ... save post
    eventPublisher.publishEvent(new PostPublishedEvent(authorId, postId, title));
    return toDTO(saved);
}

// notification-service: consume event
@KafkaListener(topics = "post.published")
public void onPostPublished(PostPublishedEvent event) {
    // create notification
}
```
Use **Outbox Pattern** to guarantee event delivery within the same DB transaction.

---

## Things NOT in this monolith (add on migration)

| Concern | Tool |
|---------|------|
| API Gateway | Spring Cloud Gateway |
| Service discovery | Eureka / Consul / k8s DNS |
| Distributed tracing | Micrometer + Zipkin/Jaeger |
| Circuit breaker | Resilience4j |
| Config server | Spring Cloud Config |
| Message broker | Apache Kafka or RabbitMQ |
| Centralized logging | ELK / Loki |
