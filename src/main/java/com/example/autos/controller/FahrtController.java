package com.example.autos.controller;

import com.example.autos.dto.FahrtDto;
import com.example.autos.model.Fahrt;
import com.example.autos.repository.AutoRepository;
import com.example.autos.repository.FahrtRepository;
import com.example.autos.repository.ZieleRepository;
import com.example.autos.service.FahrtService;
import com.example.autos.service.AutoService;
import com.example.autos.service.ZielService;
import com.example.autos.util.FahrtPdfExporter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.IOException;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

import com.example.autos.util.Constants;

@Controller
@RequestMapping("/fahrten")
public class FahrtController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    private static final Logger log = LoggerFactory.getLogger(FahrtController.class);

    private final FahrtRepository fahrtRepo;
    private final AutoRepository autoRepo;
    private final ZieleRepository zielRepo;
    private final FahrtService fahrtService;
    private final AutoService autoService;
    private final ZielService zielService;

    // Optional components
    private SpringTemplateEngine templateEngine;
    private FahrtPdfExporter fahrtPdfExporter;

    @Autowired
    public FahrtController(FahrtRepository fahrtRepo,
                           AutoRepository autoRepo,
                           ZieleRepository zielRepo,
                           AutoService autoService,
                           ZielService zielService,
                           FahrtService fahrtService) { // 🔥 Hinzugefügt) {
        this.fahrtRepo = fahrtRepo;
        this.autoRepo = autoRepo;
        this.zielRepo = zielRepo;
        this.fahrtService = fahrtService;
        this.zielService = zielService;
        this.autoService = autoService;
    }
    @Autowired(required = false)
    public void setTemplateEngine(SpringTemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    @Autowired(required = false)
    public void setFahrtPdfExporter(FahrtPdfExporter exporter) {
        this.fahrtPdfExporter = exporter;
    }

    @GetMapping
    public String listFahrten(
            Model model,
            HttpSession session,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer typ,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size,
            @RequestParam(defaultValue = "startzeit") String sort,
            @RequestParam(defaultValue = "desc") String order
    ) {

        // -------------------------------------------------
        // 1️⃣ Default-Jahr ermitteln
        // -------------------------------------------------
        if (year == null) {
            year = (Integer) session.getAttribute("year");
        }
        if (year == null) {
            year = Year.now().getValue();   // ✅ DEFAULT
        }

        // Session aktualisieren
        session.setAttribute("year", year);
        session.setAttribute("typ", typ);
        session.setAttribute("size", size);

        // -------------------------------------------------
        // 2️⃣ Jahre für Dropdown (dynamisch!)
        // -------------------------------------------------
        int currentYear = Year.now().getValue();

        List<Integer> jahre = java.util.stream.IntStream
                .rangeClosed(2020, currentYear + 2)
                .boxed()
                .sorted(java.util.Comparator.reverseOrder())
                .toList();

        model.addAttribute("jahre", jahre);
        model.addAttribute("year", year);
        model.addAttribute("typ", typ);

        // -------------------------------------------------
        // 3️⃣ Paging & Sortierung
        // -------------------------------------------------
        Sort.Direction direction =
                order.equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                size,
                Sort.by(direction, sort)
        );

        // -------------------------------------------------
        // 4️⃣ Daten laden
        // -------------------------------------------------
        Page<Fahrt> fahrtenPage;

        if (typ != null) {
            fahrtenPage = fahrtRepo.findByStartzeitYearAndTyp(year, typ, pageable);
        } else {
            fahrtenPage = fahrtRepo.findByStartzeitYear(year, pageable);
        }

        // -------------------------------------------------
        // 5️⃣ Model
        // -------------------------------------------------
        model.addAttribute("fahrtenPage", fahrtenPage);
        model.addAttribute("sort", sort);
        model.addAttribute("order", order);
        model.addAttribute("typen", Constants.meinFahrtStati);

        return "fahrten/list";
    }


    @GetMapping("/new")
    public String createForm(Model model) {

        FahrtDto dto = new FahrtDto();

        // -----------------------------------------
        // 1️⃣ Typ DEFAULT = Vermietung
        // -----------------------------------------
        int defaultTyp = 2; // 👈 Index von "Vermietung"
        dto.setTyp(defaultTyp);

        // -----------------------------------------
        // 2️⃣ Anlass vom letzten Eintrag
        // -----------------------------------------
        fahrtRepo.findTopByOrderByStartzeitDesc()
                .ifPresent(last -> dto.setAnlass(last.getAnlass()));

        // -----------------------------------------
        // 3️⃣ Startdatum = heute
        // -----------------------------------------
        dto.setStartzeit(LocalDate.now());

        // -----------------------------------------
        // 4️⃣ Kilometer DEFAULT = 49
        // -----------------------------------------
        fahrtRepo.findTopByOrderByStartzeitDesc()
                .ifPresentOrElse(
                        last -> dto.setKmStart(last.getKmEnde()),
                        () -> dto.setKmStart(49) // Fallback, falls noch keine Fahrt existiert
                );


        // -----------------------------------------
        // 5️⃣ Ziel DEFAULT = Oberhausen
        // -----------------------------------------
        zielRepo.findByOrtIgnoreCase("Oberhausen")
                .ifPresent(ziel -> dto.setZielId(ziel.getId()));

        // -----------------------------------------
        // Model
        // -----------------------------------------
        model.addAttribute("fahrtDto", dto);
        model.addAttribute("autos", autoRepo.findAll());
        model.addAttribute("ziele", zielRepo.findAll());
        model.addAttribute("typen", Constants.meinFahrtStati);

        return "fahrten/form";
    }


    @GetMapping("/edit/{id}")
    public String editFahrtForm(@PathVariable Long id, Model model) {
        Fahrt fahrt = fahrtService.findById(id);
        FahrtDto dto = convertToDto(fahrt); // mappe das Entity in das DTO
        model.addAttribute("fahrtDto", dto);  // << das ist der wichtige Fix!
        model.addAttribute("autos", autoRepo.findAll());
        model.addAttribute("ziele", zielRepo.findAll());
        model.addAttribute("typen", Constants.meinFahrtStati); // 👈 Add this
        return "fahrten/form";
    }
    private FahrtDto convertToDto(Fahrt fahrt) {
        FahrtDto dto = new FahrtDto();
        dto.setId(fahrt.getId());
        dto.setAnlass(fahrt.getAnlass());
        dto.setKmStart(fahrt.getKmStart());
        dto.setKmEnde(fahrt.getKmEnde());
        dto.setKmGesamt(fahrt.getKmGesamt());
        dto.setStartzeit(fahrt.getStartzeit().toLocalDate()); // ✅
        dto.setAnkunftszeit(fahrt.getAnkunftszeit().toLocalDate()); // ✅
        if (fahrt.getAuto() != null) {
            dto.setAutoId(fahrt.getAuto().getId());
        }
        if (fahrt.getZiel() != null) {
            dto.setZielId(fahrt.getZiel().getId());
        }
        return dto;
    }


    @PostMapping("/edit/{id}")
    public String updateFahrt(@PathVariable Long id, @ModelAttribute Fahrt updatedFahrt) {
        Fahrt fahrt = fahrtRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid ID: " + id));
        fahrt.setStartzeit(updatedFahrt.getStartzeit());
        fahrt.setAnkunftszeit(updatedFahrt.getAnkunftszeit());
        fahrt.setAnlass(updatedFahrt.getAnlass());
        fahrt.setKmStart(updatedFahrt.getKmStart());
        fahrt.setKmEnde(updatedFahrt.getKmEnde());
        fahrt.setAuto(updatedFahrt.getAuto());
        fahrt.setZiel(updatedFahrt.getZiel());
        fahrtRepo.save(fahrt);
        return "redirect:/fahrten";
    }

    @PostMapping("/save")
    public String saveFahrt(@Valid @ModelAttribute("fahrtDto") FahrtDto fahrtDto,
                            BindingResult result,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("autos", autoRepo.findAll());
            model.addAttribute("ziele", zielRepo.findAll());
            model.addAttribute("typen", Constants.meinFahrtStati);
            return "fahrten/form";
        }

        fahrtService.save(fahrtDto);
        redirectAttributes.addFlashAttribute("successMessage", "Fahrt erfolgreich gespeichert.");
        return "redirect:/fahrten";
    }

    @PostMapping("/delete/{id}")
    public String deleteFahrt(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Fahrt fahrt = fahrtRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ungültige Fahrt-ID: " + id));

        fahrtRepo.delete(fahrt);

        redirectAttributes.addFlashAttribute("successMessage", "Fahrt erfolgreich gelöscht.");
        return "redirect:/fahrten";
    }


    @GetMapping("/export")
    public void exportToPdf(@RequestParam(required = false) Integer year,
                            @RequestParam(required = false) Integer typ,
                            HttpServletResponse response) throws IOException {

        ZonedDateTime from, to;

        if (year != null) {
            from = ZonedDateTime.of(LocalDate.of(year, 1, 1), LocalTime.MIN, ZoneId.of("Europe/Berlin"));
            to = from.plusYears(1).minusNanos(1);
        } else {
            from = ZonedDateTime.of(LocalDate.of(1900, 1, 1), LocalTime.MIN, ZoneId.of("Europe/Berlin"));
            to = ZonedDateTime.now();
        }

        List<Fahrt> fahrten = fahrtService.findAllByYearAndTyp(year, typ);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=fahrten.pdf");

        fahrtPdfExporter.export(response.getOutputStream(), fahrten, typ, Constants.meinFahrtStati);
    }

}