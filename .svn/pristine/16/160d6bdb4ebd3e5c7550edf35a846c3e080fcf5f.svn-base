package com.example.autos.repository;

import com.example.autos.model.Auto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AutoRepository extends JpaRepository<Auto, Long> {
    List<Auto> findByKennzeichenContainingIgnoreCase(String kennzeichen);
    Page<Auto> findByMakeContainingIgnoreCase(String make, Pageable pageable); // ⬅️ Diese Methode
}