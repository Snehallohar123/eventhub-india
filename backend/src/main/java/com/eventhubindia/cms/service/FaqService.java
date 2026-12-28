package com.eventhubindia.cms.service;

import com.eventhubindia.cms.dto.FaqDtos;
import com.eventhubindia.cms.entity.Faq;
import com.eventhubindia.cms.repository.FaqRepository;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FaqService {

    private final FaqRepository faqRepository;

    // ---------- public ----------

    @Transactional(readOnly = true)
    public List<FaqDtos.Response> listAll() {
        return faqRepository.findAllByOrderBySortOrderAsc().stream().map(this::toDto).toList();
    }

    // ---------- admin ----------

    @Transactional
    public FaqDtos.Response create(FaqDtos.CreateRequest request) {
        Faq faq = Faq.builder()
                .question(request.getQuestion())
                .answer(request.getAnswer())
                .translations(request.getTranslations())
                .sortOrder(request.getSortOrder())
                .build();

        return toDto(faqRepository.save(faq));
    }

    @Transactional
    public FaqDtos.Response update(UUID id, FaqDtos.UpdateRequest request) {
        Faq faq = loadById(id);

        if (request.getQuestion() != null) faq.setQuestion(request.getQuestion());
        if (request.getAnswer() != null) faq.setAnswer(request.getAnswer());
        if (request.getTranslations() != null) faq.setTranslations(request.getTranslations());
        if (request.getSortOrder() != null) faq.setSortOrder(request.getSortOrder());

        return toDto(faqRepository.save(faq));
    }

    @Transactional
    public void delete(UUID id) {
        Faq faq = loadById(id);
        faq.markDeleted();
        faqRepository.save(faq);
    }

    private Faq loadById(UUID id) {
        return faqRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FAQ not found"));
    }

    private FaqDtos.Response toDto(Faq faq) {
        return FaqDtos.Response.builder()
                .id(faq.getId())
                .question(faq.getQuestion())
                .answer(faq.getAnswer())
                .translations(faq.getTranslations())
                .sortOrder(faq.getSortOrder())
                .build();
    }
}
