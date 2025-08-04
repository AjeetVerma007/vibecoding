package com.vibecoding.cognitiveHelpdesk.service;

import com.vibecoding.cognitiveHelpdesk.entity.*;
import com.vibecoding.cognitiveHelpdesk.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private TicketMessageRepository messageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private AIService aiService;

    /**
     * Creates a new ticket and processes it with AI
     */
    public Ticket createTicket(String title, String description, Long userId, Long categoryId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId).orElse(null);
        }
        
        // If no category provided, let AI suggest one
        if (category == null) {
            category = aiService.suggestCategory(title, description);
        }
        
        Ticket ticket = new Ticket(title, description, user, category);
        ticket = ticketRepository.save(ticket);
        
        // Add initial user message
        TicketMessage userMessage = new TicketMessage(ticket, description, 
                TicketMessage.MessageSender.USER, user.getName());
        messageRepository.save(userMessage);
        
        // Process with AI
        processTicketWithAI(ticket);
        
        return ticket;
    }

    /**
     * Processes a ticket with AI and generates automated response
     */
    public void processTicketWithAI(Ticket ticket) {
        AIService.AIResponse aiResponse = aiService.analyzeTicket(ticket);
        
        // Save AI response as a message
        TicketMessage aiMessage = new TicketMessage(ticket, aiResponse.getResponse(),
                TicketMessage.MessageSender.AI_BOT, "Cognitive Assistant");
        aiMessage.setAiConfidence(aiResponse.getConfidence());
        aiMessage.setKnowledgeBaseId(aiResponse.getKnowledgeBaseId());
        messageRepository.save(aiMessage);
        
        // Update ticket with AI suggestions
        ticket.setAiSuggestedSolution(aiResponse.getResponse());
        ticket.setAiConfidence(aiResponse.getConfidence());
        
        // Auto-resolve if confidence is high enough
        if (aiResponse.isCanAutoResolve()) {
            ticket.setStatus(Ticket.TicketStatus.RESOLVED);
            ticket.setResolvedByAi(true);
            ticket.setResolution(aiResponse.getResponse());
        } else if (aiResponse.getConfidence() < 50) {
            // Escalate to human if confidence is low
            ticket.setStatus(Ticket.TicketStatus.ESCALATED);
            assignToAgent(ticket);
        }
        
        ticketRepository.save(ticket);
    }

    /**
     * Adds a user message to a ticket
     */
    public TicketMessage addUserMessage(Long ticketId, String content, Long userId) {
        Ticket ticket = getTicketById(ticketId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        TicketMessage message = new TicketMessage(ticket, content,
                TicketMessage.MessageSender.USER, user.getName());
        message = messageRepository.save(message);
        
        // If ticket was previously resolved by AI, reopen it
        if (ticket.getResolvedByAi() && ticket.getStatus() == Ticket.TicketStatus.RESOLVED) {
            ticket.setStatus(Ticket.TicketStatus.OPEN);
            ticketRepository.save(ticket);
            
            // Try AI analysis again with new information
            processTicketWithAI(ticket);
        }
        
        return message;
    }

    /**
     * Provides feedback on AI response
     */
    public void provideFeedback(Long messageId, boolean isHelpful) {
        messageRepository.findById(messageId).ifPresent(message -> {
            if (message.getIsAiResponse()) {
                message.setIsHelpful(isHelpful);
                messageRepository.save(message);
                
                // Send feedback to AI service for learning
                aiService.processFeedback(message.getKnowledgeBaseId(), isHelpful);
                
                // If feedback is negative, escalate ticket
                if (!isHelpful && message.getTicket().getStatus() == Ticket.TicketStatus.RESOLVED) {
                    Ticket ticket = message.getTicket();
                    ticket.setStatus(Ticket.TicketStatus.ESCALATED);
                    assignToAgent(ticket);
                    ticketRepository.save(ticket);
                }
            }
        });
    }

    /**
     * Resolves a ticket manually
     */
    public Ticket resolveTicket(Long ticketId, String resolution, Long agentId) {
        Ticket ticket = getTicketById(ticketId);
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
        
        ticket.setStatus(Ticket.TicketStatus.RESOLVED);
        ticket.setResolution(resolution);
        ticket.setResolvedByAi(false);
        
        // Add resolution message
        TicketMessage resolutionMessage = new TicketMessage(ticket, resolution,
                TicketMessage.MessageSender.AGENT, agent.getName());
        messageRepository.save(resolutionMessage);
        
        ticket = ticketRepository.save(ticket);
        
        // Let AI learn from this resolution
        aiService.learnFromTicket(ticket);
        
        return ticket;
    }

    /**
     * Updates user satisfaction rating
     */
    public void updateSatisfaction(Long ticketId, int satisfaction) {
        Ticket ticket = getTicketById(ticketId);
        ticket.setUserSatisfaction(satisfaction);
        ticketRepository.save(ticket);
        
        // If satisfaction is high and resolved by AI, strengthen the knowledge
        if (satisfaction >= 4 && ticket.getResolvedByAi()) {
            aiService.learnFromTicket(ticket);
        }
    }

    /**
     * Assigns ticket to least busy support agent
     */
    private void assignToAgent(Ticket ticket) {
        List<User> agents = userRepository.findLeastBusySupportAgents();
        if (!agents.isEmpty()) {
            ticket.setAssignedTo(agents.get(0));
            ticket.setStatus(Ticket.TicketStatus.IN_PROGRESS);
        }
    }

    /**
     * Gets ticket by ID
     */
    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    /**
     * Gets all tickets for a user
     */
    public Page<Ticket> getUserTickets(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ticketRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }

    /**
     * Gets all tickets by status
     */
    public List<Ticket> getTicketsByStatus(Ticket.TicketStatus status) {
        return ticketRepository.findByStatusOrderByPriorityAndCreatedAt(status);
    }

    /**
     * Gets ticket messages
     */
    public List<TicketMessage> getTicketMessages(Long ticketId) {
        Ticket ticket = getTicketById(ticketId);
        return messageRepository.findByTicketOrderByCreatedAtAsc(ticket);
    }

    /**
     * Searches tickets by keyword
     */
    public List<Ticket> searchTickets(String keyword) {
        return ticketRepository.findByKeyword(keyword);
    }

    /**
     * Gets dashboard statistics
     */
    public DashboardStats getDashboardStats() {
        long totalTickets = ticketRepository.count();
        long aiResolvedTickets = ticketRepository.countResolvedByAi();
        Double avgSatisfaction = ticketRepository.getAverageUserSatisfaction();
        
        List<Ticket> openTickets = ticketRepository.findByStatus(Ticket.TicketStatus.OPEN);
        List<Ticket> resolvedTickets = ticketRepository.findByStatus(Ticket.TicketStatus.RESOLVED);
        
        return new DashboardStats(
                totalTickets,
                openTickets.size(),
                resolvedTickets.size(),
                aiResolvedTickets,
                avgSatisfaction != null ? avgSatisfaction : 0.0
        );
    }

    /**
     * Dashboard statistics wrapper
     */
    public static class DashboardStats {
        private long totalTickets;
        private long openTickets;
        private long resolvedTickets;
        private long aiResolvedTickets;
        private double averageSatisfaction;

        public DashboardStats(long totalTickets, long openTickets, long resolvedTickets, 
                             long aiResolvedTickets, double averageSatisfaction) {
            this.totalTickets = totalTickets;
            this.openTickets = openTickets;
            this.resolvedTickets = resolvedTickets;
            this.aiResolvedTickets = aiResolvedTickets;
            this.averageSatisfaction = averageSatisfaction;
        }

        // Getters
        public long getTotalTickets() { return totalTickets; }
        public long getOpenTickets() { return openTickets; }
        public long getResolvedTickets() { return resolvedTickets; }
        public long getAiResolvedTickets() { return aiResolvedTickets; }
        public double getAverageSatisfaction() { return averageSatisfaction; }
    }
} 