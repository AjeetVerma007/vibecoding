package com.vibecoding.cognitiveHelpdesk.repository;

import com.vibecoding.cognitiveHelpdesk.entity.User;
import com.vibecoding.cognitiveHelpdesk.entity.User.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    List<User> findByRole(UserRole role);
    
    List<User> findByDepartment(String department);
    
    @Query("SELECT u FROM User u WHERE u.role = 'SUPPORT_AGENT' AND u.id IN " +
           "(SELECT t.assignedTo.id FROM Ticket t GROUP BY t.assignedTo.id " +
           "ORDER BY COUNT(t) ASC)")
    List<User> findLeastBusySupportAgents();
    
    boolean existsByEmail(String email);
} 