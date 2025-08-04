package com.vibecoding.cognitiveHelpdesk.controller;

import com.vibecoding.cognitiveHelpdesk.entity.Ticket;
import com.vibecoding.cognitiveHelpdesk.entity.TicketMessage;
import com.vibecoding.cognitiveHelpdesk.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    /**
     * Create a new ticket
     */
    @PostMapping
    public ResponseEntity<Ticket> createTicket(@RequestBody CreateTicketRequest request) {
        try {
            Ticket ticket = ticketService.createTicket(
                    request.getTitle(),
                    request.getDescription(),
                    request.getUserId(),
                    request.getCategoryId()
            );
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get ticket by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicket(@PathVariable Long id) {
        try {
            Ticket ticket = ticketService.getTicketById(id);
            return ResponseEntity.ok(ticket);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get tickets for a user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<Ticket>> getUserTickets(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Ticket> tickets = ticketService.getUserTickets(userId, pageable);
            return ResponseEntity.ok(tickets);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get tickets by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Ticket>> getTicketsByStatus(@PathVariable String status) {
        try {
            Ticket.TicketStatus ticketStatus = Ticket.TicketStatus.valueOf(status.toUpperCase());
            List<Ticket> tickets = ticketService.getTicketsByStatus(ticketStatus);
            return ResponseEntity.ok(tickets);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get ticket messages
     */
    @GetMapping("/{id}/messages")
    public ResponseEntity<List<TicketMessage>> getTicketMessages(@PathVariable Long id) {
        try {
            List<TicketMessage> messages = ticketService.getTicketMessages(id);
            return ResponseEntity.ok(messages);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Add user message to ticket
     */
    @PostMapping("/{id}/messages")
    public ResponseEntity<TicketMessage> addMessage(
            @PathVariable Long id,
            @RequestBody AddMessageRequest request) {
        try {
            TicketMessage message = ticketService.addUserMessage(
                    id,
                    request.getContent(),
                    request.getUserId()
            );
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Provide feedback on AI response
     */
    @PostMapping("/messages/{messageId}/feedback")
    public ResponseEntity<Void> provideFeedback(
            @PathVariable Long messageId,
            @RequestBody Map<String, Boolean> feedback) {
        try {
            boolean isHelpful = feedback.getOrDefault("helpful", false);
            ticketService.provideFeedback(messageId, isHelpful);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Resolve ticket
     */
    @PutMapping("/{id}/resolve")
    public ResponseEntity<Ticket> resolveTicket(
            @PathVariable Long id,
            @RequestBody ResolveTicketRequest request) {
        try {
            Ticket ticket = ticketService.resolveTicket(
                    id,
                    request.getResolution(),
                    request.getAgentId()
            );
            return ResponseEntity.ok(ticket);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update user satisfaction
     */
    @PutMapping("/{id}/satisfaction")
    public ResponseEntity<Void> updateSatisfaction(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> satisfaction) {
        try {
            int rating = satisfaction.getOrDefault("rating", 0);
            if (rating < 1 || rating > 5) {
                return ResponseEntity.badRequest().build();
            }
            ticketService.updateSatisfaction(id, rating);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Search tickets
     */
    @GetMapping("/search")
    public ResponseEntity<List<Ticket>> searchTickets(@RequestParam String keyword) {
        try {
            List<Ticket> tickets = ticketService.searchTickets(keyword);
            return ResponseEntity.ok(tickets);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get dashboard statistics
     */
    @GetMapping("/dashboard/stats")
    public ResponseEntity<TicketService.DashboardStats> getDashboardStats() {
        try {
            TicketService.DashboardStats stats = ticketService.getDashboardStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Request DTOs
    public static class CreateTicketRequest {
        private String title;
        private String description;
        private Long userId;
        private Long categoryId;

        // Getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    }

    public static class AddMessageRequest {
        private String content;
        private Long userId;

        // Getters and setters
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
    }

    public static class ResolveTicketRequest {
        private String resolution;
        private Long agentId;

        // Getters and setters
        public String getResolution() { return resolution; }
        public void setResolution(String resolution) { this.resolution = resolution; }
        public Long getAgentId() { return agentId; }
        public void setAgentId(Long agentId) { this.agentId = agentId; }
    }
} 