package com.vibecoding.cognitiveHelpdesk.repository;

import com.vibecoding.cognitiveHelpdesk.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    Optional<Category> findByName(String name);
    
    @Query("SELECT c FROM Category c ORDER BY " +
           "(SELECT COUNT(t) FROM Ticket t WHERE t.category = c) DESC")
    List<Category> findByPopularity();
    
    @Query("SELECT c FROM Category c WHERE " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Category> findByKeyword(String keyword);
    
    boolean existsByName(String name);
} 