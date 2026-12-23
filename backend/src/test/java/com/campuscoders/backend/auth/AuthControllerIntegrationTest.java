package com.campuscoders.backend.auth;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.campuscoders.backend.auth.dto.ForgotPasswordRequest;
import com.campuscoders.backend.auth.dto.MessageResponse;
import com.campuscoders.backend.auth.dto.ResetPasswordRequest;
import com.campuscoders.backend.security.CustomAccessDeniedHandler;
import com.campuscoders.backend.security.CustomAuthenticationEntryPoint;
import com.campuscoders.backend.security.CustomUserDetailsService;
import com.campuscoders.backend.security.JwtService;
import com.campuscoders.backend.user.Role;
import com.campuscoders.backend.user.repository.UserRepository;

/**
 * Integration tests for AuthController that verify HTTP-layer behavior:
 * routing, request validation, JSON serialization, and status codes.
 *
 * Uses @WebMvcTest to load only the web layer (no database, no full context).
 * AuthService is mocked so we test the controller in isolation.
 *
 * addFilters = false disables Spring Security filters for these tests —
 * we're testing controller logic, not security config.
 */
@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // The service layer is mocked — we only test the HTTP layer here.
    @MockitoBean
    private AuthService authService;

    // These beans are needed by the SecurityConfig / filter chain,
    // but we're not testing security here so they're just mocked stubs.
    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @MockitoBean
    private CustomAccessDeniedHandler customAccessDeniedHandler;

    // ──────────────────────────────────────────────
    // POST /api/auth/register
    // ──────────────────────────────────────────────

    @Test
    void register_validRequest_returns200WithToken() throws Exception {
        AuthResponse mockResponse = new AuthResponse();
        mockResponse.setToken("jwt-token-123");
        mockResponse.setEmail("prakash@gmail.com");
        mockResponse.setFullName("Prakash");
        mockResponse.setRole(Role.STUDENT);
        mockResponse.setEmailVerified(true);
        mockResponse.setRequiresEmailVerification(false);

        when(authService.register(any(RegisterRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "fullName": "Prakash",
                            "email": "prakash@gmail.com",
                            "password": "secret123"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-123"))
                .andExpect(jsonPath("$.email").value("prakash@gmail.com"))
                .andExpect(jsonPath("$.fullName").value("Prakash"))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.emailVerified").value(true));
    }

    @Test
    void register_missingFullName_returns400ValidationError() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "prakash@gmail.com",
                            "password": "secret123"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.fullName").exists());
    }

    @Test
    void register_missingEmail_returns400ValidationError() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "fullName": "Prakash",
                            "password": "secret123"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void register_invalidEmailFormat_returns400ValidationError() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "fullName": "Prakash",
                            "email": "not-an-email",
                            "password": "secret123"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void register_passwordTooShort_returns400ValidationError() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "fullName": "Prakash",
                            "email": "prakash@gmail.com",
                            "password": "abc"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    @Test
    void register_duplicateEmail_returns409Conflict() throws Exception {
        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists"));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "fullName": "Prakash",
                            "email": "existing@gmail.com",
                            "password": "secret123"
                        }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }

    @Test
    void register_emptyBody_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // ──────────────────────────────────────────────
    // POST /api/auth/login
    // ──────────────────────────────────────────────

    @Test
    void login_validCredentials_returns200WithToken() throws Exception {
        AuthResponse mockResponse = new AuthResponse();
        mockResponse.setToken("jwt-token-456");
        mockResponse.setEmail("prakash@gmail.com");
        mockResponse.setFullName("Prakash");
        mockResponse.setRole(Role.STUDENT);
        mockResponse.setEmailVerified(true);

        when(authService.login(any(LoginRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "prakash@gmail.com",
                            "password": "secret123"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-456"))
                .andExpect(jsonPath("$.email").value("prakash@gmail.com"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    void login_invalidCredentials_returns401() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "prakash@gmail.com",
                            "password": "wrongpassword"
                        }
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void login_unverifiedEmail_returns403() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Please verify your email before signing in. Check your inbox for the code."));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "unverified@gmail.com",
                            "password": "secret123"
                        }
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void login_missingEmail_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "password": "secret123"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void login_missingPassword_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "prakash@gmail.com"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    // ──────────────────────────────────────────────
    // POST /api/auth/forgot-password
    // ──────────────────────────────────────────────

    @Test
    void forgotPassword_validEmail_returns200() throws Exception {
        when(authService.forgotPassword(any(ForgotPasswordRequest.class)))
                .thenReturn(new MessageResponse(
                        "If an account exists for this email, password reset instructions have been generated."));

        mockMvc.perform(post("/api/auth/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "prakash@gmail.com"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void forgotPassword_invalidEmailFormat_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "not-valid"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    // ──────────────────────────────────────────────
    // POST /api/auth/reset-password
    // ──────────────────────────────────────────────

    @Test
    void resetPassword_validToken_returns200() throws Exception {
        when(authService.resetPassword(any(ResetPasswordRequest.class)))
                .thenReturn(new MessageResponse("Password reset successful"));

        mockMvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "token": "valid-uuid-token",
                            "newPassword": "newSecret123"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset successful"));
    }

    @Test
    void resetPassword_expiredToken_returns400() throws Exception {
        when(authService.resetPassword(any(ResetPasswordRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password reset token has expired"));

        mockMvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "token": "expired-token",
                            "newPassword": "newSecret123"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Password reset token has expired"));
    }

    @Test
    void resetPassword_passwordTooShort_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "token": "valid-token",
                            "newPassword": "abc"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    // ──────────────────────────────────────────────
    // POST /api/auth/verify-email
    // ──────────────────────────────────────────────

    @Test
    void verifyEmail_validCode_returns200WithToken() throws Exception {
        AuthResponse mockResponse = new AuthResponse();
        mockResponse.setToken("jwt-after-verify");
        mockResponse.setEmail("prakash@gmail.com");
        mockResponse.setEmailVerified(true);

        when(authService.verifyEmail(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/auth/verify-email")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "prakash@gmail.com",
                            "code": "123456"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-after-verify"))
                .andExpect(jsonPath("$.emailVerified").value(true));
    }

    @Test
    void verifyEmail_invalidCodeFormat_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/verify-email")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "prakash@gmail.com",
                            "code": "abc"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verifyEmail_wrongCode_returns400() throws Exception {
        when(authService.verifyEmail(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid verification code"));

        mockMvc.perform(post("/api/auth/verify-email")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "prakash@gmail.com",
                            "code": "999999"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid verification code"));
    }

    // ──────────────────────────────────────────────
    // GET /api/auth/me (requires authentication)
    // ──────────────────────────────────────────────

    @Test
    void me_withoutContentType_returns200() throws Exception {
        CurrentUserResponse mockResponse = new CurrentUserResponse();
        mockResponse.setId(1L);
        mockResponse.setFullName("Prakash");
        mockResponse.setEmail("prakash@gmail.com");
        mockResponse.setRole(Role.STUDENT);

        when(authService.getCurrentUser("prakash@gmail.com")).thenReturn(mockResponse);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "prakash@gmail.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_STUDENT")));

        mockMvc.perform(get("/api/auth/me").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Prakash"))
                .andExpect(jsonPath("$.email").value("prakash@gmail.com"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    // ──────────────────────────────────────────────
    // POST /api/auth/resend-verification
    // ──────────────────────────────────────────────

    @Test
    void resendVerification_validEmail_returns200() throws Exception {
        when(authService.resendVerification(any()))
                .thenReturn(new MessageResponse("If an account needs verification, a new code has been sent."));

        mockMvc.perform(post("/api/auth/resend-verification")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "prakash@gmail.com"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());
    }

    // ──────────────────────────────────────────────
    // Edge cases
    // ──────────────────────────────────────────────

    @Test
    void register_noContentType_returns415() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .content("not json"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void login_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{malformed json"))
                .andExpect(status().isBadRequest());
    }
}
