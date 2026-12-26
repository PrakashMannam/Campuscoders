package com.campuscoders.backend.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.campuscoders.backend.user.User;

// Adapter class wrapping our custom User entity to satisfy Spring Security's UserDetails contract.
public class CustomUserDetails implements UserDetails {

  private final User user;

  public CustomUserDetails(User user) {
    this.user = user;
  }

  // Exposes the already-loaded User entity so controllers/services can avoid re-querying users by email.
  public User getUser() {
    return user;
  }

  // Spring Security role naming convention: Maps domain Enum Role (e.g. STUDENT -> ROLE_STUDENT) for @PreAuthorize checks.
  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
  }

  @Override
  public String getPassword() {
    return user.getPassword();
  }

  // Email acts as the unique username principal across authentication filters.
  @Override
  public String getUsername() {
    return user.getEmail();
  }

  @Override
  public boolean isEnabled() {
    return user.getEnabled();
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }
}