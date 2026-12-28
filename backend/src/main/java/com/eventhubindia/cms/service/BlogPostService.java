package com.eventhubindia.cms.service;

import com.eventhubindia.cms.dto.BlogPostDtos;
import com.eventhubindia.cms.entity.BlogPost;
import com.eventhubindia.cms.repository.BlogPostRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BlogPostService {

    private final BlogPostRepository blogPostRepository;
    private final UserRepository userRepository;

    // ---------- public ----------

    @Transactional(readOnly = true)
    public Page<BlogPostDtos.Response> listPublished(Pageable pageable) {
        OffsetDateTime now = OffsetDateTime.now();
        return blogPostRepository
                .findByPublishedAtIsNotNullAndPublishedAtLessThanEqualOrderByPublishedAtDesc(now, pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public BlogPostDtos.Response getPublishedBySlug(String slug) {
        BlogPost post = blogPostRepository
                .findBySlugAndPublishedAtIsNotNullAndPublishedAtLessThanEqual(slug, OffsetDateTime.now())
                .orElseThrow(() -> new ResourceNotFoundException("Blog post not found"));
        return toDto(post);
    }

    // ---------- admin ----------

    @Transactional(readOnly = true)
    public Page<BlogPostDtos.Response> listAll(Pageable pageable) {
        return blogPostRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toDto);
    }

    @Transactional
    public BlogPostDtos.Response create(UUID authorUserId, BlogPostDtos.CreateRequest request) {
        if (blogPostRepository.existsBySlug(request.getSlug())) {
            throw new BusinessRuleException("A blog post with slug '" + request.getSlug() + "' already exists");
        }

        User author = userRepository.findById(authorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        BlogPost post = BlogPost.builder()
                .slug(request.getSlug())
                .title(request.getTitle())
                .content(request.getContent())
                .coverImage(request.getCoverImage())
                .translations(request.getTranslations())
                .author(author)
                .publishedAt(request.isPublishNow() ? OffsetDateTime.now() : null)
                .build();

        return toDto(blogPostRepository.save(post));
    }

    @Transactional
    public BlogPostDtos.Response update(UUID id, BlogPostDtos.UpdateRequest request) {
        BlogPost post = loadById(id);

        if (request.getTitle() != null) post.setTitle(request.getTitle());
        if (request.getContent() != null) post.setContent(request.getContent());
        if (request.getCoverImage() != null) post.setCoverImage(request.getCoverImage());
        if (request.getTranslations() != null) post.setTranslations(request.getTranslations());

        return toDto(blogPostRepository.save(post));
    }

    @Transactional
    public BlogPostDtos.Response publish(UUID id) {
        BlogPost post = loadById(id);
        post.setPublishedAt(OffsetDateTime.now());
        return toDto(blogPostRepository.save(post));
    }

    @Transactional
    public BlogPostDtos.Response unpublish(UUID id) {
        BlogPost post = loadById(id);
        post.setPublishedAt(null);
        return toDto(blogPostRepository.save(post));
    }

    @Transactional
    public void delete(UUID id) {
        BlogPost post = loadById(id);
        post.markDeleted();
        blogPostRepository.save(post);
    }

    private BlogPost loadById(UUID id) {
        return blogPostRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blog post not found"));
    }

    private BlogPostDtos.Response toDto(BlogPost post) {
        return BlogPostDtos.Response.builder()
                .id(post.getId())
                .slug(post.getSlug())
                .title(post.getTitle())
                .content(post.getContent())
                .coverImage(post.getCoverImage())
                .translations(post.getTranslations())
                .authorName(post.getAuthor().getFullName())
                .publishedAt(post.getPublishedAt())
                .published(post.isPublished())
                .build();
    }
}
