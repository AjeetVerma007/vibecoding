package com.vibecoding.cognitiveHelpdesk.repository;

import com.vibecoding.cognitiveHelpdesk.entity.TicketMessage;
import com.vibecoding.cognitiveHelpdesk.entity.TicketMessage.MessageSender;
import com.vibecoding.cognitiveHelpdesk.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketMessageRepository extends JpaRepository<TicketMessage, Long> {
    
    List<TicketMessage> findByTicketOrderByCreatedAtAsc(Ticket ticket);
    
    List<TicketMessage> findByTicketAndSender(Ticket ticket, MessageSender sender);
    
    List<TicketMessage> findByIsAiResponseTrue();
    
    @Query("SELECT tm FROM TicketMessage tm WHERE tm.isAiResponse = true AND tm.isHelpful = true")
    List<TicketMessage> findHelpfulAiResponses();
    
    @Query("SELECT tm FROM TicketMessage tm WHERE tm.isAiResponse = true AND tm.isHelpful = false")
    List<TicketMessage> findUnhelpfulAiResponses();
    
    @Query("SELECT tm FROM TicketMessage tm WHERE tm.knowledgeBaseId = :kbId")
    List<TicketMessage> findByKnowledgeBaseId(@Param("kbId") Long knowledgeBaseId);
    
    @Query("SELECT COUNT(tm) FROM TicketMessage tm WHERE tm.isAiResponse = true AND tm.isHelpful = true")
    Long countHelpfulAiResponses();
    
    @Query("SELECT COUNT(tm) FROM TicketMessage tm WHERE tm.isAiResponse = true AND tm.isHelpful = false")
    Long countUnhelpfulAiResponses();
} 