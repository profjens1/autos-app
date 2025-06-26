package com.example.autos.controller;

import com.example.autos.model.Fahrt;
import com.example.autos.repository.AutoRepository;
import com.example.autos.repository.FahrtRepository;
import com.example.autos.repository.ZieleRepository;
import com.example.autos.util.FahrtPdfExporter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FahrtController.class)
class FahrtControllerPostTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FahrtRepository fahrtRepo;

    @MockBean
    private AutoRepository autoRepo;

    @MockBean
    private ZieleRepository zielRepo;

    @MockBean
    private FahrtPdfExporter pdfExporter;

    @MockBean
    private org.thymeleaf.spring6.SpringTemplateEngine templateEngine;

    @Test
    void createFahrt_shouldPersistValidDataAndRedirect() throws Exception {
        mockMvc.perform(post("/fahrten/save")
                        .with(csrf())
                        .param("startzeit", "2025-01-01T08:00")
                        .param("ankunftszeit", "2025-01-01T10:00")
                        .param("anlass", "Testfahrt")
                        .param("kmStart", "100")
                        .param("kmEnde", "150")
                        .param("auto.id", "1")
                        .param("ziel.id", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/fahrten"));
    }

    @Test
    void createFahrt_shouldReturnToFormOnValidationError() throws Exception {
        mockMvc.perform(post("/fahrten/save")
                        .with(csrf())
                        .param("startzeit", "") // invalid
                        .param("ankunftszeit", "") // invalid
                        .param("anlass", "") // invalid
                        .param("kmStart", "") // invalid
                        .param("kmEnde", "") // invalid
                )
                .andExpect(status().isOk()) // returns to form view
                .andExpect(model().attributeHasErrors("fahrt"));
    }
}
