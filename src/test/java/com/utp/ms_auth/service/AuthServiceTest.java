package com.utp.ms_auth.service;

import com.utp.ms_auth.dto.AuthResponse;
import com.utp.ms_auth.dto.LoginRequest;
import com.utp.ms_auth.dto.RegisterRequest;
import com.utp.ms_auth.entity.User;
import com.utp.ms_auth.repository.UserRepository;
import com.utp.ms_auth.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldEncodePasswordAssignDefaultRoleAndSaveUser() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("juan");
        request.setEmail("juan@utp.edu.pe");
        request.setPassword("secret123");

        when(userRepository.existsByUsername("juan")).thenReturn(false);
        when(userRepository.existsByEmail("juan@utp.edu.pe")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-pass");

        authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo("juan");
        assertThat(saved.getEmail()).isEqualTo("juan@utp.edu.pe");
        assertThat(saved.getPassword()).isEqualTo("encoded-pass");
        assertThat(saved.getRoles()).containsExactly("ROLE_USER");
        assertThat(saved.isEnabled()).isTrue();
    }

    @Test
    void register_shouldThrowWhenUsernameAlreadyExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("juan");
        request.setEmail("juan@utp.edu.pe");
        request.setPassword("secret123");

        when(userRepository.existsByUsername("juan")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("username ya existe");

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldThrowWhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("juan");
        request.setEmail("juan@utp.edu.pe");
        request.setPassword("secret123");

        when(userRepository.existsByUsername("juan")).thenReturn(false);
        when(userRepository.existsByEmail("juan@utp.edu.pe")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email ya existe");

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_shouldAuthenticateAndReturnAuthResponseWithToken() {
        LoginRequest request = new LoginRequest();
        request.setEmail("juan@utp.edu.pe");
        request.setPassword("secret123");

        User user = User.builder()
                .username("juan")
                .email("juan@utp.edu.pe")
                .roles(Set.of("ROLE_USER"))
                .enabled(true)
                .build();

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("juan@utp.edu.pe")
                .password("encoded")
                .authorities("ROLE_USER")
                .build();

        when(userRepository.findByEmail("juan@utp.edu.pe")).thenReturn(Optional.of(user));
        when(userDetailsService.loadUserByUsername("juan@utp.edu.pe")).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("jwt-token-123");

        AuthResponse response = authService.login(request);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertThat(response.getToken()).isEqualTo("jwt-token-123");
        assertThat(response.getUsername()).isEqualTo("juan");
        assertThat(response.getEmail()).isEqualTo("juan@utp.edu.pe");
        assertThat(response.getRoles()).containsExactly("ROLE_USER");
    }

    @Test
    void login_shouldPropagateExceptionWhenCredentialsAreInvalid() {
        LoginRequest request = new LoginRequest();
        request.setEmail("juan@utp.edu.pe");
        request.setPassword("wrong");

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);

        verifyNoInteractions(jwtUtil);
    }
}
