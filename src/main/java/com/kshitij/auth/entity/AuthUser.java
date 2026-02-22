package com.kshitij.auth.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Core auth user entity.
 * Table is prefixed with "auth_" to avoid conflicts with
 * any "users" table in the consuming project.
 *
 * Implements UserDetails directly — no separate wrapper needed.
 */
@Entity
@Table(name = "auth_users")
public class AuthUser implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private boolean enabled = true;
    private boolean accountNonExpired = true;
    private boolean accountNonLocked = true;
    private boolean credentialsNonExpired = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "auth_user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<AuthRole> roles = new HashSet<>();

    public AuthUser() {}

    public AuthUser(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // ---- Getters & Setters ----

    public Long getId()                         { return id; }
    public void setId(Long id)                  { this.id = id; }
    public void setUsername(String username)    { this.username = username; }
    public void setPassword(String password)    { this.password = password; }
    public void setEnabled(boolean enabled)     { this.enabled = enabled; }
    public void setRoles(Set<AuthRole> roles)   { this.roles = roles; }
    public Set<AuthRole> getRoles()             { return roles; }
    public LocalDateTime getCreatedAt()         { return createdAt; }

    // ---- UserDetails ----

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toSet());
    }

    @Override public String getPassword()               { return password; }
    @Override public String getUsername()               { return username; }
    @Override public boolean isAccountNonExpired()      { return accountNonExpired; }
    @Override public boolean isAccountNonLocked()       { return accountNonLocked; }
    @Override public boolean isCredentialsNonExpired()  { return credentialsNonExpired; }
    @Override public boolean isEnabled()                { return enabled; }
}
