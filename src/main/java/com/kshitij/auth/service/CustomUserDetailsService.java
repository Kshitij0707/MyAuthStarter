package com.kshitij.auth.service;

import com.kshitij.auth.entity.AuthUser;
import com.kshitij.auth.repo.AuthUserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Loads AuthUser from DB. AuthUser implements UserDetails directly,
 * so no wrapper needed.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AuthUserRepo userRepo;

    public CustomUserDetailsService(AuthUserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + username
                ));
    }
}
