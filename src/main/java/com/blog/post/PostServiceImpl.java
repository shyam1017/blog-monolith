package com.blog.post;

import com.blog.common.exception.ResourceNotFoundException;
import com.blog.common.exception.UnauthorizedException;
import com.blog.notification.NotificationService;
import com.blog.post.dto.CreatePostRequest;
import com.blog.post.dto.PostDTO;
import com.blog.post.dto.UpdatePostRequest;
import com.blog.tag.Tag;
import com.blog.tag.TagRepository;
import com.blog.user.User;
import com.blog.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

// MIGRATION NOTE: Three cross-module dependencies exist here:
//
//   userService       → MIGRATION: replace with UserServiceClient (Feign)
//   tagRepository     → MIGRATION: replace with TagServiceClient (Feign)
//   notificationService → MIGRATION: replace with event publish to message broker
//                         (e.g., Kafka PostPublishedEvent). notification-service consumes it.
//
// The @Transactional boundary must be broken per service after DB split.
// Compensating transactions / saga pattern will be needed for publish + notify atomicity.
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserService userService;                 // MIGRATION: → UserServiceClient (Feign)
    private final TagRepository tagRepository;             // MIGRATION: → TagServiceClient (Feign)
    private final NotificationService notificationService; // MIGRATION: → publish PostPublishedEvent

    @Override
    @Transactional
    public PostDTO createPost(Long authorId, CreatePostRequest request) {
        User author = userService.getUserEntityById(authorId);
        Set<Tag> tags = resolveTags(request.getTagIds());

        Post post = Post.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .summary(request.getSummary())
                .author(author)
                .tags(tags)
                .status(PostStatus.DRAFT)
                .build();

        return toDTO(postRepository.save(post));
    }

    @Override
    @Transactional
    public PostDTO updatePost(Long postId, Long authorId, UpdatePostRequest request) {
        Post post = getPostOwnedBy(postId, authorId);

        if (request.getTitle() != null)   post.setTitle(request.getTitle());
        if (request.getContent() != null) post.setContent(request.getContent());
        if (request.getSummary() != null) post.setSummary(request.getSummary());
        if (request.getTagIds() != null)  post.setTags(resolveTags(request.getTagIds()));

        return toDTO(postRepository.save(post));
    }

    @Override
    @Transactional
    public PostDTO publishPost(Long postId, Long authorId) {
        Post post = getPostOwnedBy(postId, authorId);
        post.setStatus(PostStatus.PUBLISHED);
        post.setPublishedAt(LocalDateTime.now());
        Post saved = postRepository.save(post);

        // MIGRATION NOTE: Synchronous cross-module call. Replace with async event:
        //   eventPublisher.publish(new PostPublishedEvent(authorId, saved.getId(), saved.getTitle()));
        // notification-service consumes PostPublishedEvent from the message broker.
        notificationService.notifyPostPublished(authorId, saved.getId(), saved.getTitle());

        return toDTO(saved);
    }

    @Override
    public PostDTO getPostById(Long id) {
        return toDTO(postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", id)));
    }

    @Override
    public Page<PostDTO> getPublishedPosts(Pageable pageable) {
        return postRepository.findByStatus(PostStatus.PUBLISHED, pageable).map(this::toDTO);
    }

    @Override
    public Page<PostDTO> getPostsByAuthor(Long authorId, Pageable pageable) {
        return postRepository.findByAuthorId(authorId, pageable).map(this::toDTO);
    }

    @Override
    public Page<PostDTO> getPostsByTag(Long tagId, Pageable pageable) {
        return postRepository.findPublishedByTagId(tagId, pageable).map(this::toDTO);
    }

    @Override
    @Transactional
    public void deletePost(Long postId, Long authorId) {
        Post post = getPostOwnedBy(postId, authorId);
        postRepository.delete(post);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Post getPostOwnedBy(Long postId, Long authorId) {
        return postRepository.findByIdAndAuthorId(postId, authorId)
                .orElseThrow(() -> new UnauthorizedException("Not your post, or post not found"));
    }

    private Set<Tag> resolveTags(Set<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) return Set.of();
        return tagIds.stream()
                .map(id -> tagRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Tag", id)))
                .collect(Collectors.toSet());
    }

    private PostDTO toDTO(Post post) {
        Set<PostDTO.TagRef> tagRefs = post.getTags().stream()
                .map(t -> new PostDTO.TagRef(t.getId(), t.getName()))
                .collect(Collectors.toSet());

        return new PostDTO(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getSummary(),
                post.getStatus().name(),
                post.getAuthor().getId(),
                post.getAuthor().getUsername(),
                tagRefs,
                post.getCreatedAt(),
                post.getUpdatedAt(),
                post.getPublishedAt()
        );
    }
}
