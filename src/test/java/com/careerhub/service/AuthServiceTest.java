package com.careerhub.service;

import com.careerhub.dto.AuthResponse;
import com.careerhub.dto.LoginRequest;
import com.careerhub.dto.RegisterRequest;
import com.careerhub.dto.TokenRefreshRequest;
import com.careerhub.dto.TokenRefreshResponse;
import com.careerhub.entity.RefreshToken;
import com.careerhub.entity.User;
import com.careerhub.entity.UserRole;
import com.careerhub.exception.EmailAlreadyExistsException;
import com.careerhub.exception.InvalidCredentialsException;
import com.careerhub.exception.TokenRefreshException;
import com.careerhub.repository.RefreshTokenRepository;
import com.careerhub.repository.UserRepository;
import com.careerhub.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;
    private RefreshToken refreshToken;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .email("test@example.com")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .build();

        loginRequest = LoginRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.ROLE_USER)
                .build();

        refreshToken = RefreshToken.builder()
                .id(1L)
                .token("mockedRefreshToken")
                .user(user)
                .expiryDate(Instant.now().plusSeconds(600))
                .revoked(false)
                .build();
    }

    @Test
    void register_Success() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateToken(user)).thenReturn("mockedToken");
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(refreshToken);

        AuthResponse response = authService.register(registerRequest);

        assertNotNull(response);
        assertEquals("mockedToken", response.getToken());
        assertEquals("mockedRefreshToken", response.getRefreshToken());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals(UserRole.ROLE_USER.name(), response.getRole());

        verify(userRepository, times(1)).existsByEmail(registerRequest.getEmail());
        verify(passwordEncoder, times(1)).encode(registerRequest.getPassword());
        verify(userRepository, times(1)).save(any(User.class));
        verify(jwtService, times(1)).generateToken(user);
        verify(refreshTokenRepository, times(1)).save(any(RefreshToken.class));
        verify(refreshTokenRepository, times(1)).deleteByUser(user);
    }

    @Test
    void register_EmailAlreadyExists() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> {
            authService.register(registerRequest);
        });

        verify(userRepository, times(1)).existsByEmail(registerRequest.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_Success() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("mockedToken");
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(refreshToken);

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("mockedToken", response.getToken());
        assertEquals("mockedRefreshToken", response.getRefreshToken());
        assertEquals("test@example.com", response.getEmail());
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByEmail(loginRequest.getEmail());
        verify(jwtService, times(1)).generateToken(user);
        verify(refreshTokenRepository, times(1)).save(any(RefreshToken.class));
        verify(refreshTokenRepository, times(1)).deleteByUser(user);
    }

    @Test
    void login_BadCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(InvalidCredentialsException.class, () -> {
            authService.login(loginRequest);
        });

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void login_UserNotFound() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> {
            authService.login(loginRequest);
        });

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByEmail(loginRequest.getEmail());
        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    void refresh_Success() {
        TokenRefreshRequest request = new TokenRefreshRequest("mockedRefreshToken");
        RefreshToken rotatedRefreshToken = RefreshToken.builder()
                .id(2L)
                .token("newRotatedRefreshToken")
                .user(user)
                .expiryDate(Instant.now().plusSeconds(600))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken("mockedRefreshToken")).thenReturn(Optional.of(refreshToken));
        when(jwtService.generateToken(user)).thenReturn("newMockedToken");
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(rotatedRefreshToken);

        TokenRefreshResponse response = authService.refresh(request);

        assertNotNull(response);
        assertEquals("newMockedToken", response.getToken());
        assertEquals("newRotatedRefreshToken", response.getRefreshToken());

        verify(refreshTokenRepository, times(1)).findByToken("mockedRefreshToken");
        verify(refreshTokenRepository, times(1)).delete(refreshToken);
        verify(refreshTokenRepository, times(1)).save(any(RefreshToken.class));
        verify(jwtService, times(1)).generateToken(user);
    }

    @Test
    void refresh_TokenNotFound() {
        TokenRefreshRequest request = new TokenRefreshRequest("unknownToken");
        when(refreshTokenRepository.findByToken("unknownToken")).thenReturn(Optional.empty());

        assertThrows(TokenRefreshException.class, () -> {
            authService.refresh(request);
        });

        verify(refreshTokenRepository, times(1)).findByToken("unknownToken");
        verify(refreshTokenRepository, never()).delete(any(RefreshToken.class));
    }

    @Test
    void refresh_TokenRevoked() {
        TokenRefreshRequest request = new TokenRefreshRequest("revokedToken");
        refreshToken.setRevoked(true);
        when(refreshTokenRepository.findByToken("revokedToken")).thenReturn(Optional.of(refreshToken));

        assertThrows(TokenRefreshException.class, () -> {
            authService.refresh(request);
        });

        verify(refreshTokenRepository, times(1)).findByToken("revokedToken");
        verify(refreshTokenRepository, never()).delete(any(RefreshToken.class));
    }

    @Test
    void refresh_TokenExpired() {
        TokenRefreshRequest request = new TokenRefreshRequest("expiredToken");
        refreshToken.setExpiryDate(Instant.now().minusSeconds(10));
        when(refreshTokenRepository.findByToken("expiredToken")).thenReturn(Optional.of(refreshToken));

        assertThrows(TokenRefreshException.class, () -> {
            authService.refresh(request);
        });

        verify(refreshTokenRepository, times(1)).findByToken("expiredToken");
        verify(refreshTokenRepository, times(1)).delete(refreshToken);
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }
}
