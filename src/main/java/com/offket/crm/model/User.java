package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_users_org", columnList = "organization_id"),
    @Index(name= "idx_users_team", columnList = "team_id"),
    @Index(name = "idx_users_email", columnList = "email")
})
public class User extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash")
    private String password; // Nullable for OAuth users

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "team_id")
    private Long teamId;

    // OAuth2 fields
    @Column(name = "oauth_provider")
    private String oauthProvider; // GOOGLE, GITHUB, etc.

    @Column(name = "oauth_provider_id")
    private String oauthProviderId; // Provider's user ID

    @Column(name = "oauth_name")
    private String oauthName; // Name from OAuth provider

    @Column(name = "oauth_picture_url", length = 500)
    private String oauthPictureUrl; // Profile picture URL from OAuth provider
    
    // Helper methods for compatibility
    public boolean isActive() {
        return active != null ? active : false;
    }
    
    public Long getOrganizationId() {
        return organizationId;
    }
    
    public Long getTeamId() {
        return teamId;
    }
    
    // Getter methods for compatibility
    public String getName() { return username; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Set<Role> getRoles() { return roles; }
    public String getRole() { return roles != null && !roles.isEmpty() ? roles.iterator().next().getName() : null; }
}