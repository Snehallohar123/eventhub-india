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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public, read-only CMS endpoints. Already covered by the existing
 * "/api/v1/cms/**" -> permitAll() rule in SecurityConfig — no security
 * changes needed for this controller.
 */
@RestController
@RequestMapping("/api/v1/cms")
@RequiredArgsConstructor
@Tag(name = "CMS (public)", description = "Published pages, blog posts, and FAQs")
public class CmsController {

    private final CmsPageService cmsPageService;
    private final BlogPostService blogPostService;
    private final FaqService faqService;

    @GetMapping("/pages/{slug}")
    @Operation(summary = "Get a published static page by slug")
    public ResponseEntity<ApiResponse<CmsPageDtos.Response>> getPage(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(cmsPageService.getPublishedBySlug(slug)));
    }

    @GetMapping("/blogs")
    @Operation(summary = "List published blog posts, newest first")
    public ResponseEntity<ApiResponse<Page<BlogPostDtos.Response>>> listBlogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(blogPostService.listPublished(PageRequest.of(page, size))));
    }

    @GetMapping("/blogs/{slug}")
    @Operation(summary = "Get a published blog post by slug")
    public ResponseEntity<ApiResponse<BlogPostDtos.Response>> getBlog(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(blogPostService.getPublishedBySlug(slug)));
    }

    @GetMapping("/faqs")
    @Operation(summary = "List all FAQs, in display order")
    public ResponseEntity<ApiResponse<List<FaqDtos.Response>>> listFaqs() {
        return ResponseEntity.ok(ApiResponse.success(faqService.listAll()));
    }
}
