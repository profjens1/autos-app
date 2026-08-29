package com.example.autos.repository;

import com.example.autos.model.Fahrzeugbeleg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FahrzeugbelegRepository extends JpaRepository<Fahrzeugbeleg, Long> {

    List<Fahrzeugbeleg> findAllByOrderByBelegdatumDesc();

    List<Fahrzeugbeleg> findByAutoIdOrderByBelegdatumDesc(Long autoId);

    /**
     * Summe der Bruttobetraege eines Fahrzeugs. Belege ohne Betrag
     * (etwa Werkstattauftraege ohne Preise) zaehlen nicht mit.
     */
    @Query("select coalesce(sum(b.brutto), 0) from Fahrzeugbeleg b where b.auto.id = :autoId")
    BigDecimal summeBruttoByAutoId(Long autoId);
}
