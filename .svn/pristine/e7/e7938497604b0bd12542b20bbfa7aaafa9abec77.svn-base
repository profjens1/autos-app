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

    private static final Logger log = LoggerFactory.getLogger(FahrtController.class);

    private final FahrtRepository fahrtRepo;
    private final AutoRepository autoRepo;
    private final ZieleRepository zielRepo;
    private final SpringTemplateEngine templateEngine;
    private final FahrtPdfExporter fahrtPdfExporter;
    private final FahrtService fahrtService;
    private final AutoService autoService;
    private final ZielService zielService;

    @Autowired
    public FahrtController(FahrtRepository fahrtRepo,
                           AutoRepository autoRepo,
                           ZieleRepository zielRepo,
                           SpringTemplateEngine templateEngine,
                           FahrtPdfExporter fahrtPdfExporter,
                           AutoService autoService,
                           ZielService zielService,
                           FahrtService fahrtService) { // 🔥 Hinzugefügt) {
        this.fahrtRepo = fahrtRepo;
        this.autoRepo = autoRepo;
        this.zielRepo = zielRepo;
        this.templateEngine = templateEngine;
        this.fahrtPdfExporter = fahrtPdfExporter;
        this.fahrtService = fahrtService;
        this.zielService = zielService;
        this.autoService = autoService;
    }

    @GetMapping
    public String listFahrten(Model model,
                              HttpSession session,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") Integer size,
                              @RequestParam(value = "year", required = false) Integer yearParam,
                              @RequestParam(value = "typ", required = false) Integer typFahrt,
                              @RequestParam(defaultValue = "startzeit") String dateField,
                              @RequestParam(defaultValue = "startzeit") String sort,
                              @RequestParam(defaultValue = "desc") String order) {

        List<Fahrt> fahrten = new ArrayList<>(); // Initialisierung

        // 🧠 Load from session if missing in request
        if (yearParam == null) yearParam = (Integer) session.getAttribute("year");
        if (typFahrt == null) typFahrt = (Integer) session.getAttribute("typ");
        if (size == null) size = (Integer) session.getAttribute("size");

        // 🕓 If still null, set default year = current
        if (yearParam == null) yearParam = LocalDate.now().getYear();
        if (size == null) size = 25;

        // 💾 Save current values back to session
        session.setAttribute("year", yearParam);
        session.setAttribute("typ", typFahrt);
        session.setAttribute("size", size);


        // Falls kein Jahr angegeben wurde → aktuelles Jahr verwenden
        Page<Fahrt> fahrtenPage = null;
        if (yearParam != null) {
            ZonedDateTime from = LocalDate.of(yearParam, 1, 1).atStartOfDay(ZoneId.of("Europe/Berlin")).withZoneSameInstant(ZoneOffset.UTC);
            ZonedDateTime to = from.plusYears(1);
            fahrtenPage = fahrtService.findFahrtenByYear(from, to);
        }

        Integer year = (yearParam != null) ? yearParam : Year.now().getValue();
        model.addAttribute("year", year);

        Sort.Direction direction = order.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(0, page), size, Sort.by(direction, sort));

        ZonedDateTime from = null;
        ZonedDateTime to = null;
        ZoneId berlin = ZoneId.of("Europe/Berlin");


        from = LocalDate.of(year, 1, 1)
                .atStartOfDay(berlin)
                .withZoneSameInstant(ZoneOffset.UTC);  // 🧠 Umrechnung in UTC

        to = LocalDate.of(year, 12, 31)
                .atTime(23, 59, 59)
                .atZone(berlin)
                .withZoneSameInstant(ZoneOffset.UTC);  // 🧠 Umrechnung in UTC

        log.info("Filterzeitraum: von {} bis {}, dateField={}", from, to, dateField);

        log.info("==== ZEITRAUM-FILTER ====");
        log.info("FROM: {} ({})", from, from.withZoneSameInstant(berlin));
        log.info("TO  : {} ({})", to, to.withZoneSameInstant(berlin));
        log.info("==== END ====");

        Page<Fahrt> fahrtPage;

        if (typFahrt != null) {
            fahrtPage = fahrtRepo.findByStartzeitYearAndTyp(year, typFahrt, pageable);
        } else if (year != null) {
            fahrtPage = fahrtRepo.findByStartzeitYear(year, pageable);
        } else if (typFahrt != null) {
            fahrtPage = fahrtRepo.findByTyp(typFahrt, pageable);
        } else {
            fahrtPage = fahrtRepo.findAll(pageable);
        }

        if (fahrtPage.isEmpty()) {
            log.warn("⚠️ Keine Fahrten im angegebenen Zeitraum.");
        }

        fahrtPage.forEach(f -> log.info("Fahrt ID {}: {} – {}", f.getId(), f.getStartzeit(), f.getAnkunftszeit()));

        model.addAttribute("fahrtenPage", fahrtPage); // ✅ this line is required
        model.addAttribute("jahre", fahrtService.findDistinctYears());
        model.addAttribute("typ", typFahrt);
        model.addAttribute("fahrten", fahrtPage);
        model.addAttribute("year", year);
        model.addAttribute("sort", sort);
        model.addAttribute("order", order);
        model.addAttribute("dateField", dateField);
        model.addAttribute("jahre", List.of(2025, 2024, 2023, 2022, 2021, 2020)); // oder dynamisch berechnen
        model.addAttribute("typen", Constants.meinFahrtStati);  // 👈 Use your existing constant

        return "fahrten/list"; // ggf. anpassen
    }
    @GetMapping("/fahrten")
    public String listFahrten(Model model) {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Europe/Berlin"));
        ZonedDateTime from = now.minusMonths(1);
        ZonedDateTime to = now.plusDays(3);

        List<Fahrt> fahrten = fahrtService.fetchRecentFahrten(from, to);
        model.addAttribute("fahrtenPage", fahrten); // ✅ this line is required
        model.addAttribute("fahrten", fahrten); // simple List<Fahrt>
        model.addAttribute("jahre", fahrtService.findDistinctYears()); // in case dropdown remains
        model.addAttribute("year", null);
        model.addAttribute("dateField", "startzeit"); // optional if not filtering

        return "fahrten/list";
    }
    @GetMapping("/new")
    public String createForm(Model model) {
        FahrtDto fahrtDto = new FahrtDto();
        model.addAttribute("fahrtDto", new FahrtDto()); // <<< wichtig
        model.addAttribute("autos", autoRepo.findAll());
        model.addAttribute("ziele", zielRepo.findAll());
        model.addAttribute("typen", Constants.meinFahrtStati); // 👈 Add this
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
        dto.setStartzeit(fahrt.getStartzeit().toLocalDateTime()); // ✅
        dto.setAnkunftszeit(fahrt.getAnkunftszeit().toLocalDateTime()); // ✅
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

        FahrtPdfExporter.export(response.getOutputStream(), fahrten, typ, Constants.meinFahrtStati);
    }

}