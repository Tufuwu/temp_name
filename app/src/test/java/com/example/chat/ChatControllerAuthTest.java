package com.example.chat;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.example.auth.AuthWebConfig;
import com.example.auth.JwtAuthInterceptor;
import com.example.auth.JwtService;
import com.example.workflow.WorkflowService;

@WebMvcTest(ChatController.class)
@Import({ AuthWebConfig.class, JwtAuthInterceptor.class })
@TestPropertySource(properties = "jwt.secret=test-secret-must-be-at-least-32-bytes")
public class ChatControllerAuthTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    public void chatRequiresLogin() throws Exception {
        mockMvc.perform(post("/chat")
                .contentType("application/json")
                .content("{\"message\":\"hello\"}"))
                .andExpect(status().isUnauthorized());
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        WorkflowService workflowService() {
            return new WorkflowService(null, null, null, null, null);
        }

        @Bean
        JwtService jwtService() {
            return new JwtService("test-secret-must-be-at-least-32-bytes", 3600);
        }
    }
}
