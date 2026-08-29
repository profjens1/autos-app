package com.example.autos.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FahrtControllerPostTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void createFahrt_shouldPersistValidDataAndRedirect() throws Exception {

        mockMvc.perform(post("/fahrten/save")
                        .with(csrf())
                        // ✅ NUR DATE – kein T, keine Uhrzeit
                        .param("startzeit", "2025-01-01")
                        .param("ankunftszeit", "2025-01-01")
                        .param("anlass", "Testfahrt")
                        .param("kmStart", "100")
                        .param("kmEnde", "150")
                        .param("autoId", "1")
                        .param("zielId", "1")
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/fahrten"));
    }
}
