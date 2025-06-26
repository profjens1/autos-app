package com.example.autos.controller;

import com.example.autos.model.Fahrt;
import com.example.autos.service.FahrtService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FahrtController.class)
class FahrtControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FahrtService fahrtService;

    @Test
    void listFahrten_shouldReturnFilteredFahrten_withUTCandBerlinTimezone() throws Exception {
        // GIVEN
        ZonedDateTime berlinFrom = ZonedDateTime.of(2025, 1, 1, 0, 0, 0, 0, ZoneId.of("Europe/Berlin"));
        ZonedDateTime berlinTo = ZonedDateTime.of(2025, 12, 31, 23, 59, 59, 0, ZoneId.of("Europe/Berlin"));

        ZonedDateTime utcStart = berlinFrom.withZoneSameInstant(ZoneId.of("UTC"));
        ZonedDateTime utcEnd = berlinTo.withZoneSameInstant(ZoneId.of("UTC"));

        Fahrt testFahrt = new Fahrt();
        testFahrt.setAnlass("Zeitzonen-Test");
        testFahrt.setStartzeit(utcStart);
        testFahrt.setAnkunftszeit(utcEnd);

        when(fahrtService.findFahrtenByDateFieldBetween(Mockito.any(), Mockito.any(), Mockito.eq("startzeit"), Mockito.any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(testFahrt)));

        // WHEN + THEN
        mockMvc.perform(get("/fahrten")
                        .param("year", "2025")
                        .param("dateField", "startzeit"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("fahrten"))
                .andExpect(model().attributeExists("year"))
                .andExpect(model().attribute("fahrten", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(model().attribute("year", 2025))
                .andExpect(view().name("list")); // Thymeleaf-Template
    }
}
