package com.vibecoding.cognitiveHelpdesk.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "knowledge_base")
public class KnowledgeBase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(nullable = false)
    private String title;
    
    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String question;
    
    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String answer;
    
    @Column(columnDefinition = "TEXT")
    private String keywords;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
    
    @Column(nullable = false)
    private Integer confidence = 100;
    
    @Column(name = "usage_count", nullable = false)
    private Integer usageCount = 0;
    
    @Column(name = "success_rate", nullable = false)
    private Double successRate = 100.0;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private String createdBy = "SYSTEM";
    
    // Source of the knowledge (MANUAL, AI_LEARNED, TICKET_RESOLVED)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KnowledgeSource source = KnowledgeSource.MANUAL;
    
    public enum KnowledgeSource {
        MANUAL, AI_LEARNED, TICKET_RESOLVED
    }
    
    // Constructors
    public KnowledgeBase() {
        this.createdAt = LocalDateTime.now();
    }
    
    public KnowledgeBase(String title, String question, String answer, Category category) {
        this();
        this.title = title;
        this.question = question;
        this.answer = answer;
        this.category = category;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getQuestion() {
        return question;
    }
    
    public void setQuestion(String question) {
        this.question = question;
    }
    
    public String getAnswer() {
        return answer;
    }
    
    public void setAnswer(String answer) {
        this.answer = answer;
    }
    
    public String getKeywords() {
        return keywords;
    }
    
    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }
    
    public Category getCategory() {
        return category;
    }
    
    public void setCategory(Category category) {
        this.category = category;
    }
    
    public Integer getConfidence() {
        return confidence;
    }
    
    public void setConfidence(Integer confidence) {
        this.confidence = confidence;
    }
    
    public Integer getUsageCount() {
        return usageCount;
    }
    
    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }
    
    public Double getSuccessRate() {
        return successRate;
    }
    
    public void setSuccessRate(Double successRate) {
        this.successRate = successRate;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public KnowledgeSource getSource() {
        return source;
    }
    
    public void setSource(KnowledgeSource source) {
        this.source = source;
    }
    
    // Utility methods
    public void incrementUsage() {
        this.usageCount++;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateSuccessRate(boolean wasSuccessful) {
        // Simple success rate calculation
        double currentSuccessful = this.successRate * this.usageCount / 100.0;
        if (wasSuccessful) {
            currentSuccessful++;
        }
        this.usageCount++;
        this.successRate = (currentSuccessful / this.usageCount) * 100.0;
        this.updatedAt = LocalDateTime.now();
    }
} 