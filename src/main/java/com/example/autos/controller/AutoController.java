// --- AutoController.java ---
package com.example.autos.controller;

import com.example.autos.model.Auto;
import jakarta.validation.Valid;
import com.example.autos.repository.AutoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/autos")
public class AutoController {
    private final AutoRepository autoRepo;

    public AutoController(AutoRepository autoRepo) {
        this.autoRepo = autoRepo;
    }
    @GetMapping("/")
    public String home() {
        return "index";
    }
    @GetMapping("")
    public String listAutos(

        @RequestParam(required = false) String keyword,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "make") String sort,
        @RequestParam(defaultValue = "asc") String dir,
        Model model
    ) {
        System.out.println("Listing autos...");

        Pageable pageable = PageRequest.of(page, 5, Sort.by(Sort.Direction.fromString(dir), sort));
        Page<Auto> autos = (keyword != null && !keyword.isBlank())
            ? autoRepo.findByMakeContainingIgnoreCase(keyword, pageable)
            : autoRepo.findAll(pageable);

        model.addAttribute("autos", autos.getContent());
        model.addAttribute("page", autos);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "autos/list";
    }

    @GetMapping("/edit/{id}")
    public String editAuto(@PathVariable Long id, Model model) {
        Auto auto = (id == 0) ? new Auto() : autoRepo.findById(id).orElse(new Auto());
        model.addAttribute("auto",auto);
        return "autos/edit";
    }

    @PostMapping("/save")
    public String saveAuto(@Valid @ModelAttribute Auto auto, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("auto", auto);
            return "autos/edit";
        }
        autoRepo.save(auto);
        return "redirect:/autos";
    }

    @GetMapping("/delete/{id}")
    public String deleteAuto(@PathVariable Long id) {
        autoRepo.deleteById(id);
        return "redirect:/autos";
    }
}
