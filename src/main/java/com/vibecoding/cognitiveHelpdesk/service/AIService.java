package com.vibecoding.cognitiveHelpdesk.service;

import com.vibecoding.cognitiveHelpdesk.entity.*;
import com.vibecoding.cognitiveHelpdesk.repository.KnowledgeBaseRepository;
import com.vibecoding.cognitiveHelpdesk.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AIService {

    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Analyzes a ticket and suggests a solution based on knowledge base
     */
    public AIResponse analyzeTicket(Ticket ticket) {
        String query = ticket.getTitle() + " " + ticket.getDescription();
        
        // Find potential solutions
        List<KnowledgeBase> solutions = findSimilarSolutions(query, ticket.getCategory());
        
        if (solutions.isEmpty()) {
            return new AIResponse(
                "I couldn't find a specific solution for this issue. Let me escalate this to a human agent.",
                30,
                null,
                false
            );
        }
        
        KnowledgeBase bestMatch = solutions.get(0);
        int confidence = calculateConfidence(query, bestMatch);
        
        // Update usage statistics
        bestMatch.incrementUsage();
        knowledgeBaseRepository.save(bestMatch);
        
        return new AIResponse(
            bestMatch.getAnswer(),
            confidence,
            bestMatch.getId(),
            confidence >= 70
        );
    }

    /**
     * Suggests a category for a ticket based on content analysis
     */
    public Category suggestCategory(String title, String description) {
        String content = (title + " " + description).toLowerCase();
        
        // Simple keyword-based categorization
        Map<String, List<String>> categoryKeywords = getCategoryKeywords();
        
        Category bestMatch = null;
        int maxScore = 0;
        
        for (Category category : categoryRepository.findAll()) {
            String categoryName = category.getName().toLowerCase();
            List<String> keywords = categoryKeywords.getOrDefault(categoryName, new ArrayList<>());
            
            int score = 0;
            for (String keyword : keywords) {
                if (content.contains(keyword.toLowerCase())) {
                    score += 10;
                }
            }
            
            // Boost score if category name appears in content
            if (content.contains(categoryName)) {
                score += 20;
            }
            
            if (score > maxScore) {
                maxScore = score;
                bestMatch = category;
            }
        }
        
        return bestMatch;
    }

    /**
     * Processes user feedback on AI responses
     */
    public void processFeedback(Long knowledgeBaseId, boolean wasHelpful) {
        if (knowledgeBaseId != null) {
            knowledgeBaseRepository.findById(knowledgeBaseId).ifPresent(kb -> {
                kb.updateSuccessRate(wasHelpful);
                knowledgeBaseRepository.save(kb);
            });
        }
    }

    /**
     * Learns from resolved tickets to enhance knowledge base
     */
    public void learnFromTicket(Ticket ticket) {
        if (ticket.getStatus() == Ticket.TicketStatus.RESOLVED && 
            ticket.getResolution() != null && 
            ticket.getUserSatisfaction() != null && 
            ticket.getUserSatisfaction() >= 4) {
            
            // Create new knowledge base entry from successful resolution
            KnowledgeBase newKnowledge = new KnowledgeBase();
            newKnowledge.setTitle("Auto-learned: " + ticket.getTitle());
            newKnowledge.setQuestion(ticket.getDescription());
            newKnowledge.setAnswer(ticket.getResolution());
            newKnowledge.setCategory(ticket.getCategory());
            newKnowledge.setSource(KnowledgeBase.KnowledgeSource.TICKET_RESOLVED);
            newKnowledge.setKeywords(extractKeywords(ticket.getTitle() + " " + ticket.getDescription()));
            newKnowledge.setConfidence(85); // Start with moderate confidence
            
            knowledgeBaseRepository.save(newKnowledge);
        }
    }

    /**
     * Finds similar solutions in knowledge base
     */
    private List<KnowledgeBase> findSimilarSolutions(String query, Category category) {
        String[] keywords = extractKeywords(query).split(" ");
        List<KnowledgeBase> candidates = new ArrayList<>();
        
        // Search by keywords
        for (String keyword : keywords) {
            if (keyword.length() > 3) { // Only search meaningful keywords
                candidates.addAll(knowledgeBaseRepository.findByKeyword(keyword.trim()));
            }
        }
        
        // Filter by category if available
        if (category != null) {
            candidates.addAll(knowledgeBaseRepository.findByCategoryAndKeyword(category, query));
        }
        
        // Remove duplicates and sort by relevance
        return candidates.stream()
                .distinct()
                .filter(kb -> kb.getIsActive())
                .sorted((a, b) -> {
                    // Sort by success rate and usage count
                    double scoreA = a.getSuccessRate() * 0.7 + a.getUsageCount() * 0.3;
                    double scoreB = b.getSuccessRate() * 0.7 + b.getUsageCount() * 0.3;
                    return Double.compare(scoreB, scoreA);
                })
                .collect(Collectors.toList());
    }

    /**
     * Calculates confidence score for a solution match
     */
    private int calculateConfidence(String query, KnowledgeBase solution) {
        String[] queryWords = query.toLowerCase().split("\\s+");
        String solutionText = (solution.getQuestion() + " " + solution.getKeywords()).toLowerCase();
        
        int matches = 0;
        for (String word : queryWords) {
            if (word.length() > 3 && solutionText.contains(word)) {
                matches++;
            }
        }
        
        // Base confidence on keyword matches and solution statistics
        int baseConfidence = Math.min(90, (matches * 20) + 30);
        int historyBonus = (int) (solution.getSuccessRate() * 0.1);
        
        return Math.min(95, baseConfidence + historyBonus);
    }

    /**
     * Extracts keywords from text
     */
    private String extractKeywords(String text) {
        // Simple keyword extraction - remove common words
        Set<String> stopWords = Set.of("the", "is", "are", "was", "were", "and", "or", "but", 
                                      "in", "on", "at", "to", "for", "of", "with", "by", "a", "an");
        
        return Arrays.stream(text.toLowerCase().split("\\s+"))
                .filter(word -> word.length() > 3)
                .filter(word -> !stopWords.contains(word))
                .filter(word -> word.matches("[a-zA-Z]+"))
                .distinct()
                .collect(Collectors.joining(" "));
    }

    /**
     * Gets predefined category keywords for classification
     */
    private Map<String, List<String>> getCategoryKeywords() {
        Map<String, List<String>> keywords = new HashMap<>();
        
        keywords.put("hardware", Arrays.asList("computer", "laptop", "monitor", "keyboard", "mouse", 
                                              "printer", "screen", "device", "equipment", "broken", "damaged"));
        
        keywords.put("software", Arrays.asList("application", "program", "software", "install", "update", 
                                              "crash", "error", "bug", "system", "windows", "mac"));
        
        keywords.put("network", Arrays.asList("internet", "wifi", "connection", "network", "vpn", 
                                             "email", "server", "slow", "disconnect", "access"));
        
        keywords.put("account", Arrays.asList("password", "login", "account", "access", "permission", 
                                             "user", "authentication", "security", "locked"));
        
        keywords.put("general", Arrays.asList("help", "support", "question", "how", "what", "why"));
        
        return keywords;
    }

    /**
     * AI Response wrapper class
     */
    public static class AIResponse {
        private String response;
        private int confidence;
        private Long knowledgeBaseId;
        private boolean canAutoResolve;

        public AIResponse(String response, int confidence, Long knowledgeBaseId, boolean canAutoResolve) {
            this.response = response;
            this.confidence = confidence;
            this.knowledgeBaseId = knowledgeBaseId;
            this.canAutoResolve = canAutoResolve;
        }

        // Getters
        public String getResponse() { return response; }
        public int getConfidence() { return confidence; }
        public Long getKnowledgeBaseId() { return knowledgeBaseId; }
        public boolean isCanAutoResolve() { return canAutoResolve; }
    }
} 