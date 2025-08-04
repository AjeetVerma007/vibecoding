package com.vibecoding.cognitiveHelpdesk.repository;

import com.vibecoding.cognitiveHelpdesk.entity.Ticket;
import com.vibecoding.cognitiveHelpdesk.entity.Ticket.TicketStatus;
import com.vibecoding.cognitiveHelpdesk.entity.Ticket.TicketPriority;
import com.vibecoding.cognitiveHelpdesk.entity.User;
import com.vibecoding.cognitiveHelpdesk.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    List<Ticket> findByUser(User user);
    
    List<Ticket> findByStatus(TicketStatus status);
    
    List<Ticket> findByPriority(TicketPriority priority);
    
    List<Ticket> findByCategory(Category category);
    
    List<Ticket> findByAssignedTo(User assignedTo);
    
    Page<Ticket> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    @Query("SELECT t FROM Ticket t WHERE t.status = :status ORDER BY t.priority DESC, t.createdAt ASC")
    List<Ticket> findByStatusOrderByPriorityAndCreatedAt(@Param("status") TicketStatus status);
    
    @Query("SELECT t FROM Ticket t WHERE t.resolvedByAi = true AND t.status = 'RESOLVED'")
    List<Ticket> findResolvedByAi();
    
    @Query("SELECT t FROM Ticket t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    List<Ticket> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Ticket> findByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.resolvedByAi = true")
    Long countResolvedByAi();
    
    @Query("SELECT AVG(t.userSatisfaction) FROM Ticket t WHERE t.userSatisfaction IS NOT NULL")
    Double getAverageUserSatisfaction();
} 