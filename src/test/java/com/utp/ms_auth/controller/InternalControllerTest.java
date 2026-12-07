package com.utp.ms_auth.controller;

import com.utp.ms_auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class InternalControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private InternalController internalController;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(internalController, "internalApiKey", "super-secret-key");
        mockMvc = MockMvcBuilders.standaloneSetup(internalController).build();
    }

    @Test
    void allEmails_shouldReturnEmailsWhenInternalKeyMatches() throws Exception {
        when(userRepository.findAllEmails()).thenReturn(List.of("a@utp.edu.pe", "b@utp.edu.pe"));

        mockMvc.perform(get("/api/auth/internal/emails")
                        .header("X-Internal-Key", "super-secret-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("a@utp.edu.pe"))
                .andExpect(jsonPath("$[1]").value("b@utp.edu.pe"));
    }

    @Test
    void allEmails_shouldReturnForbiddenWhenInternalKeyIsInvalid() throws Exception {
        mockMvc.perform(get("/api/auth/internal/emails")
                        .header("X-Internal-Key", "wrong-key"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userRepository);
    }
}
