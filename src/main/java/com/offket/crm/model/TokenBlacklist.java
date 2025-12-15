package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.Instant;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "token_blacklist")
public class TokenBlacklist extends BaseEntity {
    
    @Column(nullable = false, unique = true, length = 500)
    private String token;
    
    @Column(name = "expiry_date", nullable = false)
    private Instant expiryDate;
    
    public boolean isExpired() {
        return Instant.now().isAfter(expiryDate);
    }
}