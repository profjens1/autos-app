package com.example.autos.service;

import com.example.autos.model.Auto;
import com.example.autos.repository.AutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AutoService {

    private final AutoRepository autoRepository;

    public AutoService(AutoRepository autoRepository) {
        this.autoRepository = autoRepository;
    }

    public List<Auto> findAll() {
        return autoRepository.findAll();
    }

    public Optional<Auto> findById(Long id) {
        return autoRepository.findById(id);
    }

    public Auto save(Auto auto) {
        return autoRepository.save(auto);
    }

    public void deleteById(Long id) {
        autoRepository.deleteById(id);
    }
}
