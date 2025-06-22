package com.aiart.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * User entity for authentication and profile management
 * 
 * @author AI Art NFT Marketplace
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User implements UserDetails {

    @Id
    private String id;

    // Authentication
    private String email;
    private String password;
    private String walletAddress;
    private String nonce; // For wallet signature verification
    
    // Profile
    private String username;
    private String displayName;
    private String avatar;
    private String bio;
    private String website;
    private String twitter;
    private String instagram;
    private String discord;
    
    // OAuth
    private String googleId;
    private String googleEmail;
    private String googleName;
    private String googlePicture;
    
    // Roles and permissions
    private List<String> roles;
    private Boolean isVerified;
    private Boolean isActive;
    
    // Statistics
    private Long totalNFTs;
    private Long totalSales;
    private Long totalVolume;
    private Long followers;
    private Long following;
    
    // Timestamps
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    private LocalDateTime lastLoginAt;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .toList();
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return isActive;
    }

    @Override
    public boolean isAccountNonLocked() {
        return isActive;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return isActive;
    }

    @Override
    public boolean isEnabled() {
        return isActive;
    }
} 