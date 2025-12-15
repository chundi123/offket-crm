package com.offket.crm.repository;

import com.offket.crm.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = {"roles"})
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    
    // OAuth2 methods
    @EntityGraph(attributePaths = {"roles"})
    Optional<User> findByOauthProviderAndOauthProviderId(String oauthProvider, String oauthProviderId);
    
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u JOIN u.roles r WHERE r.name = :role")
    boolean existsByRole(String role);
    
    long countByActiveTrue();
    
    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :role AND u.active = true")
    long countByRolesContainingAndActiveTrue(String role);
    
    // Search users by username, email or role
    @Query("SELECT u FROM User u LEFT JOIN u.roles r WHERE " +
           "(:search IS NULL OR :search = '' OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:active IS NULL OR u.active = :active)")
    Page<User> searchUsers(@Param("search") String search, 
                          @Param("active") Boolean active, 
                          Pageable pageable);
                          
    // New method for automation
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findUsersByRoleName(@Param("roleName") String roleName);
}