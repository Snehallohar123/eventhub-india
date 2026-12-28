package com.eventhubindia.cms.service;

import com.eventhubindia.cms.dto.CmsPageDtos;
import com.eventhubindia.cms.entity.CmsPage;
import com.eventhubindia.cms.repository.CmsPageRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CmsPageService {

    private final CmsPageRepository cmsPageRepository;

    // ---------- public ----------

    @Transactional(readOnly = true)
    public CmsPageDtos.Response getPublishedBySlug(String slug) {
        CmsPage page = cmsPageRepository.findBySlugAndPublishedTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Page not found"));
        return toDto(page);
    }

    // ---------- admin ----------

    @Transactional(readOnly = true)
    public List<CmsPageDtos.Response> listAll() {
        return cmsPageRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CmsPageDtos.Response getById(UUID id) {
        return toDto(loadById(id));
    }

    @Transactional
    public CmsPageDtos.Response create(CmsPageDtos.CreateRequest request) {
        if (cmsPageRepository.existsBySlug(request.getSlug())) {
            throw new BusinessRuleException("A page with slug '" + request.getSlug() + "' already exists");
        }

        CmsPage page = CmsPage.builder()
                .slug(request.getSlug())
                .title(request.getTitle())
                .content(request.getContent())
                .translations(request.getTranslations())
                .published(request.isPublished())
                .build();

        return toDto(cmsPageRepository.save(page));
    }

    @Transactional
    public CmsPageDtos.Response update(UUID id, CmsPageDtos.UpdateRequest request) {
        CmsPage page = loadById(id);

        if (request.getTitle() != null) page.setTitle(request.getTitle());
        if (request.getContent() != null) page.setContent(request.getContent());
        if (request.getTranslations() != null) page.setTranslations(request.getTranslations());
        if (request.getPublished() != null) page.setPublished(request.getPublished());

        return toDto(cmsPageRepository.save(page));
    }

    @Transactional
    public void delete(UUID id) {
        CmsPage page = loadById(id);
        page.markDeleted();
        cmsPageRepository.save(page);
    }

    private CmsPage loadById(UUID id) {
        return cmsPageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Page not found"));
    }

    private CmsPageDtos.Response toDto(CmsPage page) {
        return CmsPageDtos.Response.builder()
                .id(page.getId())
                .slug(page.getSlug())
                .title(page.getTitle())
                .content(page.getContent())
                .translations(page.getTranslations())
                .published(page.isPublished())
                .updatedAt(page.getUpdatedAt())
                .build();
    }
}
