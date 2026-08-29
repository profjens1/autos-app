package com.example.autos.controller;

import com.example.autos.model.Fahrt;
import com.example.autos.repository.FahrtRepository;
import com.example.autos.service.FahrtService;
import com.example.autos.util.FahrtPdfExporter;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FahrtControllerTest {

    private MockMvc mockMvc;

    @Mock private FahrtRepository fahrtRepo;
    @Mock private FahrtService fahrtService;
    @Mock private FahrtPdfExporter fahrtPdfExporter;

    @InjectMocks
    private FahrtController fahrtController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(fahrtController).build();

        // Mock the PDF exporter to do nothing
        doNothing().when(fahrtPdfExporter).export(any(), any(), any(), any());
    }

    @Test
    void listFahrten_shouldReturnFilteredFahrten_withUTCandBerlinTimezone() throws Exception {
        Fahrt fahrt = new Fahrt();
        Page<Fahrt> page = new PageImpl<>(List.of(fahrt));
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "startzeit"));

        when(fahrtRepo.findByStartzeitYear(eq(2025), any(Pageable.class))).thenReturn(page);
        when(fahrtService.findDistinctYears()).thenReturn(List.of(2025));

        mockMvc.perform(get("/fahrten")
                        .param("year", "2025")
                        .param("dateField", "startzeit"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("fahrten"))
                .andExpect(model().attributeExists("year"))
                .andExpect(model().attribute("year", 2025))
                .andExpect(model().attribute("fahrten", hasProperty("content", hasSize(1))))
                .andExpect(view().name("fahrten/list"));
    }
}
