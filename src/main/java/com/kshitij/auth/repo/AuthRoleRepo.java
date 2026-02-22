package com.kshitij.auth.repo;

import com.kshitij.auth.entity.AuthRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthRoleRepo extends JpaRepository<AuthRole, Long> {
    Optional<AuthRole> findByName(String name);
}
