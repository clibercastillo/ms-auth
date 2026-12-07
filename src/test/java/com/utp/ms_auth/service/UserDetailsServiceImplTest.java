package com.utp.ms_auth.service;

import com.utp.ms_auth.entity.User;
import com.utp.ms_auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void loadUserByUsername_shouldReturnUserDetailsWithAuthorities() {
        User user = User.builder()
                .email("ana@utp.edu.pe")
                .password("hashed")
                .roles(Set.of("ROLE_USER", "ROLE_ADMIN"))
                .enabled(true)
                .build();

        when(userRepository.findByEmail("ana@utp.edu.pe")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("ana@utp.edu.pe");

        assertThat(details.getUsername()).isEqualTo("ana@utp.edu.pe");
        assertThat(details.getPassword()).isEqualTo("hashed");
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.getAuthorities())
                .extracting("authority")
                .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void loadUserByUsername_shouldMarkDisabledWhenUserNotEnabled() {
        User user = User.builder()
                .email("ana@utp.edu.pe")
                .password("hashed")
                .roles(Set.of("ROLE_USER"))
                .enabled(false)
                .build();

        when(userRepository.findByEmail("ana@utp.edu.pe")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("ana@utp.edu.pe");

        assertThat(details.isEnabled()).isFalse();
    }

    @Test
    void loadUserByUsername_shouldThrowWhenUserNotFound() {
        when(userRepository.findByEmail("noexiste@utp.edu.pe")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("noexiste@utp.edu.pe"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("noexiste@utp.edu.pe");
    }
}
