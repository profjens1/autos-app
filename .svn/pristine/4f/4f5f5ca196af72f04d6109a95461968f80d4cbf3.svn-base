
package com.example.autos.controller;

import com.example.autos.model.Auto;
import jakarta.validation.Valid;
import com.example.autos.repository.AutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {
    
    private final AutoRepository autoRepository;

    @Autowired
    public HomeController(AutoRepository autoRepository) {
        this.autoRepository = autoRepository;
    }
    
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("autos", autoRepository.findAll());
        model.addAttribute("auto", new Auto());
        return "index";
    }

    @PostMapping("/autos")
    public String save(@Valid Auto auto, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("autos", autoRepository.findAll());
            return "index";
        }
        autoRepository.save(auto);
        return "redirect:/";
    }

    @GetMapping("/autos/filter")
    public String filter(@RequestParam String filter, Model model) {
        model.addAttribute("autos", autoRepository.findByKennzeichenContainingIgnoreCase(filter));
        return "fragments/autoTable :: tableBody";
    }
}
