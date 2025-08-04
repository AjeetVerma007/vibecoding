package com.vibecoding.cognitiveHelpdesk.controller;

import com.vibecoding.cognitiveHelpdesk.entity.*;
import com.vibecoding.cognitiveHelpdesk.service.TicketService;
import com.vibecoding.cognitiveHelpdesk.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class WebController {

    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;

    /**
     * Home page - Dashboard
     */
    @GetMapping("/")
    public String dashboard(Model model) {
        TicketService.DashboardStats stats = ticketService.getDashboardStats();
        List<Ticket> recentTickets = ticketService.getTicketsByStatus(Ticket.TicketStatus.OPEN)
                .stream().limit(5).toList();
        
        model.addAttribute("stats", stats);
        model.addAttribute("recentTickets", recentTickets);
        model.addAttribute("pageTitle", "Dashboard");
        
        return "dashboard";
    }

    /**
     * Submit new ticket page
     */
    @GetMapping("/submit-ticket")
    public String submitTicketPage(Model model) {
        List<User> users = userRepository.findAll();
        List<Category> categories = categoryRepository.findAll();
        
        model.addAttribute("users", users);
        model.addAttribute("categories", categories);
        model.addAttribute("pageTitle", "Submit New Ticket");
        
        return "submit-ticket";
    }

    /**
     * Handle ticket submission
     */
    @PostMapping("/submit-ticket")
    public String submitTicket(@RequestParam String title,
                              @RequestParam String description,
                              @RequestParam Long userId,
                              @RequestParam(required = false) Long categoryId,
                              RedirectAttributes redirectAttributes) {
        try {
            Ticket ticket = ticketService.createTicket(title, description, userId, categoryId);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Ticket #" + ticket.getId() + " submitted successfully! Our AI assistant is analyzing your request.");
            return "redirect:/ticket/" + ticket.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error submitting ticket: " + e.getMessage());
            return "redirect:/submit-ticket";
        }
    }

    /**
     * View ticket details and chat
     */
    @GetMapping("/ticket/{id}")
    public String viewTicket(@PathVariable Long id, Model model) {
        try {
            Ticket ticket = ticketService.getTicketById(id);
            List<TicketMessage> messages = ticketService.getTicketMessages(id);
            
            model.addAttribute("ticket", ticket);
            model.addAttribute("messages", messages);
            model.addAttribute("pageTitle", "Ticket #" + id);
            
            return "ticket-details";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", "Ticket not found");
            return "error";
        }
    }

    /**
     * Add message to ticket
     */
    @PostMapping("/ticket/{id}/message")
    public String addMessage(@PathVariable Long id,
                           @RequestParam String content,
                           @RequestParam Long userId,
                           RedirectAttributes redirectAttributes) {
        try {
            ticketService.addUserMessage(id, content, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Message added successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error adding message: " + e.getMessage());
        }
        return "redirect:/ticket/" + id;
    }

    /**
     * Provide feedback on AI response
     */
    @PostMapping("/message/{messageId}/feedback")
    public String provideFeedback(@PathVariable Long messageId,
                                @RequestParam boolean helpful,
                                @RequestParam Long ticketId,
                                RedirectAttributes redirectAttributes) {
        try {
            ticketService.provideFeedback(messageId, helpful);
            redirectAttributes.addFlashAttribute("successMessage", 
                helpful ? "Thank you for your positive feedback!" : "Feedback received. A human agent will review this ticket.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error submitting feedback");
        }
        return "redirect:/ticket/" + ticketId;
    }

    /**
     * My tickets page
     */
    @GetMapping("/my-tickets")
    public String myTickets(@RequestParam(defaultValue = "1") Long userId,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        try {
            Pageable pageable = PageRequest.of(page, 10);
            var ticketsPage = ticketService.getUserTickets(userId, pageable);
            Optional<User> user = userRepository.findById(userId);
            
            model.addAttribute("ticketsPage", ticketsPage);
            model.addAttribute("user", user.orElse(null));
            model.addAttribute("currentPage", page);
            model.addAttribute("pageTitle", "My Tickets");
            
            return "my-tickets";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error loading tickets");
            return "error";
        }
    }

    /**
     * All tickets page (for agents/admins)
     */
    @GetMapping("/all-tickets")
    public String allTickets(@RequestParam(defaultValue = "OPEN") String status, Model model) {
        try {
            Ticket.TicketStatus ticketStatus = Ticket.TicketStatus.valueOf(status.toUpperCase());
            List<Ticket> tickets = ticketService.getTicketsByStatus(ticketStatus);
            
            model.addAttribute("tickets", tickets);
            model.addAttribute("selectedStatus", status);
            model.addAttribute("statuses", Ticket.TicketStatus.values());
            model.addAttribute("pageTitle", "All Tickets");
            
            return "all-tickets";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error loading tickets");
            return "error";
        }
    }

    /**
     * Knowledge base page
     */
    @GetMapping("/knowledge-base")
    public String knowledgeBase(@RequestParam(required = false) String search,
                               @RequestParam(required = false) Long categoryId,
                               Model model) {
        List<KnowledgeBase> entries;
        
        if (search != null && !search.trim().isEmpty()) {
            entries = knowledgeBaseRepository.findByKeyword(search.trim());
        } else if (categoryId != null) {
            Optional<Category> category = categoryRepository.findById(categoryId);
            entries = category.map(knowledgeBaseRepository::findByCategory)
                            .orElse(knowledgeBaseRepository.findByIsActiveTrue());
        } else {
            entries = knowledgeBaseRepository.findByIsActiveTrue();
        }
        
        List<Category> categories = categoryRepository.findAll();
        
        model.addAttribute("entries", entries);
        model.addAttribute("categories", categories);
        model.addAttribute("search", search);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("pageTitle", "Knowledge Base");
        
        return "knowledge-base";
    }

    /**
     * Rate satisfaction for resolved ticket
     */
    @PostMapping("/ticket/{id}/rate")
    public String rateSatisfaction(@PathVariable Long id,
                                  @RequestParam int rating,
                                  RedirectAttributes redirectAttributes) {
        try {
            ticketService.updateSatisfaction(id, rating);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Thank you for rating this ticket! Your feedback helps improve our service.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error submitting rating");
        }
        return "redirect:/ticket/" + id;
    }

    /**
     * Search tickets
     */
    @GetMapping("/search")
    public String searchTickets(@RequestParam String keyword, Model model) {
        try {
            List<Ticket> tickets = ticketService.searchTickets(keyword);
            
            model.addAttribute("tickets", tickets);
            model.addAttribute("keyword", keyword);
            model.addAttribute("pageTitle", "Search Results");
            
            return "search-results";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error searching tickets");
            return "error";
        }
    }

    /**
     * User selection page (simple login simulation)
     */
    @GetMapping("/select-user")
    public String selectUser(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        model.addAttribute("pageTitle", "Select User");
        return "select-user";
    }
} 