package com.example.autos.controller;

import com.example.autos.model.Ziele;
import com.example.autos.repository.ZieleRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ziele")
public class ZielController {

    @Autowired
    private ZieleRepository zielRepo;

    // Liste anzeigen
    @GetMapping
    public String listZiele(Model model) {
        model.addAttribute("ziele", zielRepo.findAll());
        return "ziele/list";
    }

    // Neues Zielformular
    @GetMapping("/new")
    public String newZiel(Model model) {
        model.addAttribute("ziel", new Ziele());
        return "ziele/form";
    }

    // Ziel bearbeiten
    @GetMapping("/edit/{id}")
    public String editZiel(@PathVariable Long id, Model model) {
        Ziele ziel = zielRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Ziel-ID nicht gefunden: " + id));
        model.addAttribute("ziel", ziel);
        return "ziele/form";
    }

    // Ziel speichern (neu oder geändert)
    @PostMapping("/save")
    public String saveZiel(@Valid @ModelAttribute("ziel") Ziele ziel,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "ziele/form";
        }
        zielRepo.save(ziel);
        redirectAttributes.addFlashAttribute("successMessage", "Ziel erfolgreich gespeichert.");
        return "redirect:/ziele";
    }

    // Ziel löschen
    @PostMapping("/delete/{id}")
    public String deleteZiel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        zielRepo.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Ziel gelöscht.");
        return "redirect:/ziele";
    }
}
