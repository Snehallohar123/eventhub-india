package com.eventhubindia.cms.controller;

import com.eventhubindia.cms.dto.BlogPostDtos;
import com.eventhubindia.cms.dto.CmsPageDtos;
import com.eventhubindia.cms.dto.FaqDtos;
import com.eventhubindia.cms.service.BlogPostService;
import com.eventhubindia.cms.service.CmsPageService;
import com.eventhubindia.cms.service.FaqService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Admin CMS write endpoints. Lives under "/api/v1/admin/**" specifically so
 * it inherits the existing SecurityConfig rule
 * ".requestMatchers(\"/api/v1/admin/**\").hasAnyRole(\"ADMIN\", \"SUPER_ADMIN\")"
 * with zero SecurityConfig changes. (Do not move these endpoints under
 * "/api/v1/cms/**" — that path is permitAll() and would make them public.)
 */
@RestController
@RequestMapping("/api/v1/admin/cms")
@RequiredArgsConstructor
@Tag(name = "CMS (admin)", description = "Create/edit/publish pages, blog posts, and FAQs")
public class CmsAdminController {

    private final CmsPageService cmsPageService;
    private final BlogPostService blogPostService;
    private final FaqService faqService;

    // ---------- Pages ----------

    @GetMapping("/pages")
    @Operation(summary = "List all pages, including unpublished")
    public ResponseEntity<ApiResponse<List<CmsPageDtos.Response>>> listPages() {
        return ResponseEntity.ok(ApiResponse.success(cmsPageService.listAll()));
    }

    @GetMapping("/pages/{id}")
    @Operation(summary = "Get one page by id, including unpublished")
    public ResponseEntity<ApiResponse<CmsPageDtos.Response>> getPage(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(cmsPageService.getById(id)));
    }

    @PostMapping("/pages")
    @Operation(summary = "Create a static page")
    public ResponseEntity<ApiResponse<CmsPageDtos.Response>> createPage(@Valid @RequestBody CmsPageDtos.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(cmsPageService.create(request)));
    }

    @PutMapping("/pages/{id}")
    @Operation(summary = "Update a page (title/content/translations/published)")
    public ResponseEntity<ApiResponse<CmsPageDtos.Response>> updatePage(
            @PathVariable UUID id, @RequestBody CmsPageDtos.UpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(cmsPageService.update(id, request)));
    }

    @DeleteMapping("/pages/{id}")
    @Operation(summary = "Delete (soft) a page")
    public ResponseEntity<ApiResponse<Void>> deletePage(@PathVariable UUID id) {
        cmsPageService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Page deleted", null));
    }

    // ---------- Blog posts ----------

    @GetMapping("/blogs")
    @Operation(summary = "List all blog posts, including drafts")
    public ResponseEntity<ApiResponse<Page<BlogPostDtos.Response>>> listBlogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(blogPostService.listAll(PageRequest.of(page, size))));
    }

    @PostMapping("/blogs")
    @Operation(summary = "Create a blog post (draft unless publishNow=true)")
    public ResponseEntity<ApiResponse<BlogPostDtos.Response>> createBlog(
            Authentication authentication, @Valid @RequestBody BlogPostDtos.CreateRequest request
    ) {
        UUID authorId = UUID.fromString(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(blogPostService.create(authorId, request)));
    }

    @PutMapping("/blogs/{id}")
    @Operation(summary = "Update a blog post's content")
    public ResponseEntity<ApiResponse<BlogPostDtos.Response>> updateBlog(
            @PathVariable UUID id, @RequestBody BlogPostDtos.UpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(blogPostService.update(id, request)));
    }

    @PatchMapping("/blogs/{id}/publish")
    @Operation(summary = "Publish a blog post now")
    public ResponseEntity<ApiResponse<BlogPostDtos.Response>> publishBlog(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(blogPostService.publish(id)));
    }

    @PatchMapping("/blogs/{id}/unpublish")
    @Operation(summary = "Unpublish a blog post (revert to draft)")
    public ResponseEntity<ApiResponse<BlogPostDtos.Response>> unpublishBlog(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(blogPostService.unpublish(id)));
    }

    @DeleteMapping("/blogs/{id}")
    @Operation(summary = "Delete (soft) a blog post")
    public ResponseEntity<ApiResponse<Void>> deleteBlog(@PathVariable UUID id) {
        blogPostService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Blog post deleted", null));
    }

    // ---------- FAQs ----------

    @PostMapping("/faqs")
    @Operation(summary = "Create an FAQ entry")
    public ResponseEntity<ApiResponse<FaqDtos.Response>> createFaq(@Valid @RequestBody FaqDtos.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(faqService.create(request)));
    }

    @PutMapping("/faqs/{id}")
    @Operation(summary = "Update an FAQ entry")
    public ResponseEntity<ApiResponse<FaqDtos.Response>> updateFaq(
            @PathVariable UUID id, @RequestBody FaqDtos.UpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(faqService.update(id, request)));
    }

    @DeleteMapping("/faqs/{id}")
    @Operation(summary = "Delete (soft) an FAQ entry")
    public ResponseEntity<ApiResponse<Void>> deleteFaq(@PathVariable UUID id) {
        faqService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("FAQ deleted", null));
    }
}
