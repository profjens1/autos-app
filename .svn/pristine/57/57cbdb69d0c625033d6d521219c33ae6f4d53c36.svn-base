package com.example.autos.service;

import com.example.autos.model.Ziele;
import com.example.autos.repository.ZieleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ZielService {

    private final ZieleRepository zielRepository;

    public ZielService(ZieleRepository zieleRepository) {
        this.zielRepository = zieleRepository;
    }

    public List<Ziele> findAll() {
        return zielRepository.findAll();
    }

    public Optional<Ziele> findById(Long id) {
        return zielRepository.findById(id);
    }

    public Ziele save(Ziele ziel) {
        return zielRepository.save(ziel);
    }

    public void deleteById(Long id) {
        zielRepository.deleteById(id);
    }
}
