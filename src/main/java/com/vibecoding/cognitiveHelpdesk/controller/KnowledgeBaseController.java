package com.vibecoding.cognitiveHelpdesk.controller;

import com.vibecoding.cognitiveHelpdesk.entity.KnowledgeBase;
import com.vibecoding.cognitiveHelpdesk.entity.Category;
import com.vibecoding.cognitiveHelpdesk.repository.KnowledgeBaseRepository;
import com.vibecoding.cognitiveHelpdesk.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/knowledge-base")
public class KnowledgeBaseController {

    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Get all knowledge base entries
     */
    @GetMapping
    public ResponseEntity<List<KnowledgeBase>> getAllKnowledgeBase() {
        List<KnowledgeBase> entries = knowledgeBaseRepository.findByIsActiveTrue();
        return ResponseEntity.ok(entries);
    }

    /**
     * Get knowledge base entry by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<KnowledgeBase> getKnowledgeBaseById(@PathVariable Long id) {
        Optional<KnowledgeBase> entry = knowledgeBaseRepository.findById(id);
        return entry.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get knowledge base entries by category
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<KnowledgeBase>> getKnowledgeBaseByCategory(@PathVariable Long categoryId) {
        Optional<Category> category = categoryRepository.findById(categoryId);
        if (category.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        List<KnowledgeBase> entries = knowledgeBaseRepository.findByCategory(category.get());
        return ResponseEntity.ok(entries);
    }

    /**
     * Search knowledge base entries
     */
    @GetMapping("/search")
    public ResponseEntity<List<KnowledgeBase>> searchKnowledgeBase(@RequestParam String keyword) {
        List<KnowledgeBase> entries = knowledgeBaseRepository.findByKeyword(keyword);
        return ResponseEntity.ok(entries);
    }

    /**
     * Get most used knowledge base entries
     */
    @GetMapping("/most-used")
    public ResponseEntity<List<KnowledgeBase>> getMostUsedKnowledgeBase() {
        List<KnowledgeBase> entries = knowledgeBaseRepository.findMostUsed();
        return ResponseEntity.ok(entries);
    }

    /**
     * Get highest success rate knowledge base entries
     */
    @GetMapping("/highest-success")
    public ResponseEntity<List<KnowledgeBase>> getHighestSuccessRateKnowledgeBase() {
        List<KnowledgeBase> entries = knowledgeBaseRepository.findHighestSuccessRate();
        return ResponseEntity.ok(entries);
    }

    /**
     * Get knowledge base entries by source
     */
    @GetMapping("/source/{source}")
    public ResponseEntity<List<KnowledgeBase>> getKnowledgeBaseBySource(@PathVariable String source) {
        try {
            KnowledgeBase.KnowledgeSource knowledgeSource = 
                KnowledgeBase.KnowledgeSource.valueOf(source.toUpperCase());
            List<KnowledgeBase> entries = knowledgeBaseRepository.findBySource(knowledgeSource);
            return ResponseEntity.ok(entries);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Create new knowledge base entry
     */
    @PostMapping
    public ResponseEntity<KnowledgeBase> createKnowledgeBase(@RequestBody CreateKnowledgeBaseRequest request) {
        try {
            Category category = null;
            if (request.getCategoryId() != null) {
                category = categoryRepository.findById(request.getCategoryId()).orElse(null);
            }

            KnowledgeBase entry = new KnowledgeBase(
                    request.getTitle(),
                    request.getQuestion(),
                    request.getAnswer(),
                    category
            );
            
            if (request.getKeywords() != null) {
                entry.setKeywords(request.getKeywords());
            }
            if (request.getConfidence() != null) {
                entry.setConfidence(request.getConfidence());
            }
            if (request.getCreatedBy() != null) {
                entry.setCreatedBy(request.getCreatedBy());
            }

            KnowledgeBase savedEntry = knowledgeBaseRepository.save(entry);
            return ResponseEntity.ok(savedEntry);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update knowledge base entry
     */
    @PutMapping("/{id}")
    public ResponseEntity<KnowledgeBase> updateKnowledgeBase(
            @PathVariable Long id, @RequestBody UpdateKnowledgeBaseRequest request) {
        Optional<KnowledgeBase> optionalEntry = knowledgeBaseRepository.findById(id);
        if (optionalEntry.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            KnowledgeBase entry = optionalEntry.get();
            
            if (request.getTitle() != null) {
                entry.setTitle(request.getTitle());
            }
            if (request.getQuestion() != null) {
                entry.setQuestion(request.getQuestion());
            }
            if (request.getAnswer() != null) {
                entry.setAnswer(request.getAnswer());
            }
            if (request.getKeywords() != null) {
                entry.setKeywords(request.getKeywords());
            }
            if (request.getCategoryId() != null) {
                Category category = categoryRepository.findById(request.getCategoryId()).orElse(null);
                entry.setCategory(category);
            }
            if (request.getConfidence() != null) {
                entry.setConfidence(request.getConfidence());
            }
            if (request.getIsActive() != null) {
                entry.setIsActive(request.getIsActive());
            }
            
            entry.setUpdatedAt(LocalDateTime.now());

            KnowledgeBase updatedEntry = knowledgeBaseRepository.save(entry);
            return ResponseEntity.ok(updatedEntry);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Deactivate knowledge base entry
     */
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<KnowledgeBase> deactivateKnowledgeBase(@PathVariable Long id) {
        Optional<KnowledgeBase> optionalEntry = knowledgeBaseRepository.findById(id);
        if (optionalEntry.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        KnowledgeBase entry = optionalEntry.get();
        entry.setIsActive(false);
        entry.setUpdatedAt(LocalDateTime.now());
        
        KnowledgeBase updatedEntry = knowledgeBaseRepository.save(entry);
        return ResponseEntity.ok(updatedEntry);
    }

    /**
     * Delete knowledge base entry
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKnowledgeBase(@PathVariable Long id) {
        if (!knowledgeBaseRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        knowledgeBaseRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // Request DTOs
    public static class CreateKnowledgeBaseRequest {
        private String title;
        private String question;
        private String answer;
        private String keywords;
        private Long categoryId;
        private Integer confidence;
        private String createdBy;

        // Getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
        public String getKeywords() { return keywords; }
        public void setKeywords(String keywords) { this.keywords = keywords; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public Integer getConfidence() { return confidence; }
        public void setConfidence(Integer confidence) { this.confidence = confidence; }
        public String getCreatedBy() { return createdBy; }
        public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    }

    public static class UpdateKnowledgeBaseRequest {
        private String title;
        private String question;
        private String answer;
        private String keywords;
        private Long categoryId;
        private Integer confidence;
        private Boolean isActive;

        // Getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
        public String getKeywords() { return keywords; }
        public void setKeywords(String keywords) { this.keywords = keywords; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public Integer getConfidence() { return confidence; }
        public void setConfidence(Integer confidence) { this.confidence = confidence; }
        public Boolean getIsActive() { return isActive; }
        public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    }
} 