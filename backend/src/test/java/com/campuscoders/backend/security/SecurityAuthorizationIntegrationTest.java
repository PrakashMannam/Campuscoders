package com.campuscoders.backend.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.campuscoders.backend.user.Role;
import com.campuscoders.backend.user.User;
import com.campuscoders.backend.user.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityAuthorizationIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private JwtService jwtService;

  private String studentToken;
  private String adminToken;
  private String disabledToken;

  @BeforeEach
  void setUp() {
    User student = createUser("sec-student@campus.com", Role.STUDENT, true);
    User admin = createUser("sec-admin@campus.com", Role.ADMIN, true);
    User disabled = createUser("sec-disabled@campus.com", Role.STUDENT, false);

    studentToken = jwtService.generateToken(student);
    adminToken = jwtService.generateToken(admin);
    disabledToken = jwtService.generateToken(disabled);
  }

  @Test
  void publicEndpoints_allowAnonymousAccess() throws Exception {
    mockMvc.perform(get("/api/health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("ok"));

    mockMvc.perform(get("/api/learning-paths"))
        .andExpect(status().isOk());
  }

  @Test
  void protectedEndpoints_withoutToken_return401Json() throws Exception {
    mockMvc.perform(get("/api/auth/me"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));

    mockMvc.perform(get("/api/admin/users"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  void invalidOrDisabledToken_returns401() throws Exception {
    mockMvc.perform(get("/api/auth/me")
            .header("Authorization", "Bearer not-a-valid-jwt"))
        .andExpect(status().isUnauthorized());

    mockMvc.perform(get("/api/auth/me")
            .header("Authorization", "Bearer " + disabledToken))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void student_canAccessOwnAccount_butGets403OnAdminRoutes() throws Exception {
    mockMvc.perform(get("/api/auth/me")
            .header("Authorization", "Bearer " + studentToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("sec-student@campus.com"));

    mockMvc.perform(get("/api/admin/users")
            .header("Authorization", "Bearer " + studentToken))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403));
  }

  @Test
  void admin_canAccessAdminRoutes() throws Exception {
    mockMvc.perform(get("/api/admin/users")
            .header("Authorization", "Bearer " + adminToken))
        .andExpect(status().isOk());
  }

  @Test
  void corsPreflight_allowsConfiguredOriginOnly() throws Exception {
    mockMvc.perform(options("/api/auth/login")
            .header("Origin", "http://localhost:3000")
            .header("Access-Control-Request-Method", "POST"))
        .andExpect(status().isOk())
        .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));

    mockMvc.perform(options("/api/auth/login")
            .header("Origin", "https://evil.example.com")
            .header("Access-Control-Request-Method", "POST"))
        .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
  }

  private User createUser(String email, Role role, boolean enabled) {
    User user = new User();
    user.setFullName("Test User");
    user.setEmail(email);
    user.setPassword(passwordEncoder.encode("secret123"));
    user.setRole(role);
    user.setEnabled(enabled);
    user.setEmailVerified(true);
    return userRepository.save(user);
  }
}
