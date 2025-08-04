package com.vibecoding.cognitiveHelpdesk.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_messages")
public class TicketMessage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;
    
    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageSender sender;
    
    @Column(name = "sender_name")
    private String senderName;
    
    @Column(name = "is_ai_response", nullable = false)
    private Boolean isAiResponse = false;
    
    @Column(name = "ai_confidence")
    private Integer aiConfidence;
    
    @Column(name = "knowledge_base_id")
    private Long knowledgeBaseId; // Reference to the knowledge base entry used
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "is_helpful")
    private Boolean isHelpful; // User feedback on AI responses
    
    public enum MessageSender {
        USER, AGENT, AI_BOT, SYSTEM
    }
    
    // Constructors
    public TicketMessage() {
        this.createdAt = LocalDateTime.now();
    }
    
    public TicketMessage(Ticket ticket, String content, MessageSender sender, String senderName) {
        this();
        this.ticket = ticket;
        this.content = content;
        this.sender = sender;
        this.senderName = senderName;
        this.isAiResponse = (sender == MessageSender.AI_BOT);
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Ticket getTicket() {
        return ticket;
    }
    
    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public MessageSender getSender() {
        return sender;
    }
    
    public void setSender(MessageSender sender) {
        this.sender = sender;
        this.isAiResponse = (sender == MessageSender.AI_BOT);
    }
    
    public String getSenderName() {
        return senderName;
    }
    
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
    
    public Boolean getIsAiResponse() {
        return isAiResponse;
    }
    
    public void setIsAiResponse(Boolean isAiResponse) {
        this.isAiResponse = isAiResponse;
    }
    
    public Integer getAiConfidence() {
        return aiConfidence;
    }
    
    public void setAiConfidence(Integer aiConfidence) {
        this.aiConfidence = aiConfidence;
    }
    
    public Long getKnowledgeBaseId() {
        return knowledgeBaseId;
    }
    
    public void setKnowledgeBaseId(Long knowledgeBaseId) {
        this.knowledgeBaseId = knowledgeBaseId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Boolean getIsHelpful() {
        return isHelpful;
    }
    
    public void setIsHelpful(Boolean isHelpful) {
        this.isHelpful = isHelpful;
    }
} 