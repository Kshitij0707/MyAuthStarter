package com.kshitij.auth.entity;

import jakarta.persistence.*;

/**
 * Role entity. Names must follow Spring Security convention: ROLE_USER, ROLE_ADMIN.
 * Seeded automatically via src/main/resources/data.sql.
 * Table prefixed "auth_" to avoid conflicts.
 */
@Entity
@Table(name = "auth_roles")
public class AuthRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    public AuthRole() {}

    public AuthRole(String name) {
        this.name = name;
    }

    public Long getId()              { return id; }
    public void setId(Long id)       { this.id = id; }
    public String getName()          { return name; }
    public void setName(String name) { this.name = name; }
}
