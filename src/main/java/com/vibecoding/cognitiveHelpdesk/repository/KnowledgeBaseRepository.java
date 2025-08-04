package com.vibecoding.cognitiveHelpdesk.repository;

import com.vibecoding.cognitiveHelpdesk.entity.KnowledgeBase;
import com.vibecoding.cognitiveHelpdesk.entity.KnowledgeBase.KnowledgeSource;
import com.vibecoding.cognitiveHelpdesk.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Long> {
    
    List<KnowledgeBase> findByCategory(Category category);
    
    List<KnowledgeBase> findBySource(KnowledgeSource source);
    
    List<KnowledgeBase> findByIsActiveTrue();
    
    @Query("SELECT kb FROM KnowledgeBase kb WHERE kb.isActive = true ORDER BY kb.usageCount DESC")
    List<KnowledgeBase> findMostUsed();
    
    @Query("SELECT kb FROM KnowledgeBase kb WHERE kb.isActive = true ORDER BY kb.successRate DESC")
    List<KnowledgeBase> findHighestSuccessRate();
    
    @Query("SELECT kb FROM KnowledgeBase kb WHERE kb.isActive = true AND " +
           "(LOWER(kb.question) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(kb.answer) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(kb.keywords) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<KnowledgeBase> findByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT kb FROM KnowledgeBase kb WHERE kb.isActive = true AND " +
           "kb.confidence >= :minConfidence ORDER BY kb.confidence DESC")
    List<KnowledgeBase> findByMinimumConfidence(@Param("minConfidence") Integer minConfidence);
    
    @Query(value = "SELECT kb.* FROM knowledge_base kb WHERE kb.is_active = true AND " +
           "MATCH(kb.question, kb.answer, kb.keywords) AGAINST (:searchText IN NATURAL LANGUAGE MODE) " +
           "ORDER BY MATCH(kb.question, kb.answer, kb.keywords) AGAINST (:searchText IN NATURAL LANGUAGE MODE) DESC",
           nativeQuery = true)
    List<KnowledgeBase> findBySimilarContent(@Param("searchText") String searchText);
    
    @Query("SELECT DISTINCT kb FROM KnowledgeBase kb WHERE kb.isActive = true AND " +
           "kb.category = :category AND " +
           "(LOWER(kb.question) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(kb.keywords) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<KnowledgeBase> findByCategoryAndKeyword(@Param("category") Category category, 
                                                @Param("keyword") String keyword);
} 