package com.example.autos.controller;

import com.example.autos.model.Auto;
import com.example.autos.model.Fahrzeugbeleg;
import com.example.autos.repository.AutoRepository;
import com.example.autos.repository.FahrzeugbelegRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/belege")
public class FahrzeugbelegController {

    private static final Logger log = LoggerFactory.getLogger(FahrzeugbelegController.class);

    private final FahrzeugbelegRepository belegRepo;
    private final AutoRepository autoRepo;

    /**
     * Verzeichnis mit den abgelegten PDFs, darunter je Kennzeichen ein Unterordner.
     * Im Container per Volume aus ~/fahrzeugbelege eingebunden, siehe docker-compose.yml.
     */
    private final Path belegVerzeichnis;

    public FahrzeugbelegController(FahrzeugbelegRepository belegRepo,
                                   AutoRepository autoRepo,
                                   @Value("${autos.belege.verzeichnis:/app/belege}") String verzeichnis) {
        this.belegRepo = belegRepo;
        this.autoRepo = autoRepo;
        this.belegVerzeichnis = Paths.get(verzeichnis).toAbsolutePath().normalize();
    }

    @GetMapping("")
    public String listBelege(@RequestParam(required = false) Long autoId, Model model) {
        List<Fahrzeugbeleg> belege = (autoId == null)
                ? belegRepo.findAllByOrderByBelegdatumDesc()
                : belegRepo.findByAutoIdOrderByBelegdatumDesc(autoId);

        BigDecimal summe = belege.stream()
                .map(Fahrzeugbeleg::getBrutto)
                .filter(b -> b != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("belege", belege);
        model.addAttribute("autos", autoRepo.findAll());
        model.addAttribute("autoId", autoId);
        model.addAttribute("summe", summe);
        model.addAttribute("anzahlOhneBetrag",
                belege.stream().filter(b -> b.getBrutto() == null).count());
        return "belege/list";
    }

    /**
     * Liefert eine hinterlegte PDF aus. Der Ordner richtet sich nach dem
     * Kennzeichen des FAHRZEUGS, nicht nach dem des Belegs: Belege von vor
     * einer Umschreibung tragen ein abweichendes Kennzeichen, liegen aber
     * im Ordner des Fahrzeugs.
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<FileSystemResource> pdf(@PathVariable Long id,
                                                  @RequestParam String datei) {
        Optional<Fahrzeugbeleg> gefunden = belegRepo.findById(id);
        if (gefunden.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Fahrzeugbeleg beleg = gefunden.get();

        // Nur Dateien ausliefern, die an diesem Beleg auch wirklich hinterlegt sind.
        if (!beleg.getPdfDateien().contains(datei)) {
            log.warn("PDF-Zugriff abgelehnt: '{}' gehoert nicht zu Beleg {}", datei, id);
            return ResponseEntity.notFound().build();
        }

        Auto auto = beleg.getAuto();
        if (auto == null || auto.getKennzeichen() == null) {
            return ResponseEntity.notFound().build();
        }

        Path ziel = belegVerzeichnis.resolve(auto.getKennzeichen()).resolve(datei).normalize();

        // Path-Traversal ausschliessen: der aufgeloeste Pfad muss unterhalb
        // des Belegverzeichnisses bleiben.
        if (!ziel.startsWith(belegVerzeichnis)) {
            log.warn("PDF-Zugriff abgelehnt, Pfad ausserhalb des Verzeichnisses: {}", ziel);
            return ResponseEntity.notFound().build();
        }
        if (!Files.isReadable(ziel)) {
            log.warn("PDF nicht lesbar: {}", ziel);
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename*=UTF-8''" + encode(datei))
                .body(new FileSystemResource(ziel));
    }

    private String encode(String dateiname) {
        try {
            return URLEncoder.encode(dateiname, StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return "beleg.pdf";
        }
    }
}
