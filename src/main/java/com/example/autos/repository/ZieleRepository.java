package com.example.autos.repository;

import com.example.autos.model.Ziele;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ZieleRepository extends JpaRepository<Ziele, Long> {
    Ziele findByBezeichnung(String bezeichnung);

    Optional<Ziele> findByOrtIgnoreCase(String ort);
}
