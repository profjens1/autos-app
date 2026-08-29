package com.example.autos.repository;

import com.example.autos.model.Fahrt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FahrtRepository extends JpaRepository<Fahrt, Long>, JpaSpecificationExecutor<Fahrt> {
    Page<Fahrt> findAll(Pageable pageable);
    Page<Fahrt> findByStartzeitBetween(ZonedDateTime from, ZonedDateTime to, Pageable pageable);
    Page<Fahrt> findByAnkunftszeitBetween(ZonedDateTime from, ZonedDateTime to, Pageable pageable);

    @Query(value = "SELECT * FROM fahrt f WHERE EXTRACT(YEAR FROM f.startzeit) = :year AND f.typ = :typ",
            countQuery = "SELECT COUNT(*) FROM fahrt f WHERE EXTRACT(YEAR FROM f.startzeit) = :year AND f.typ = :typ",
            nativeQuery = true)
    Page<Fahrt> findByStartzeitYearAndTyp(@Param("year") Integer year, @Param("typ") Integer typ, Pageable pageable);

    @Query(value = "SELECT * FROM fahrt f WHERE EXTRACT(YEAR FROM f.startzeit) = :year",
            countQuery = "SELECT COUNT(*) FROM fahrt f WHERE EXTRACT(YEAR FROM f.startzeit) = :year",
            nativeQuery = true)
    Page<Fahrt> findByStartzeitYear(@Param("year") Integer year, Pageable pageable);

    Page<Fahrt> findByTyp(Integer typ, Pageable pageable);


    @Query("SELECT DISTINCT EXTRACT(YEAR FROM f.startzeit) FROM Fahrt f ORDER BY EXTRACT(YEAR FROM f.startzeit) DESC")
    List<Integer> findDistinctYears();// assuming you added a custom @Query for this

    List<Fahrt> findByStartzeitBetween(ZonedDateTime from, ZonedDateTime to);

    List<Fahrt> findByStartzeitBetweenAndTyp(ZonedDateTime from, ZonedDateTime to, Integer typ);

    Optional<Fahrt> findTopByOrderByStartzeitDesc();

/* Gemini
    @Query("SELECT f FROM Fahrt f WHERE f.departureTime >= :start AND f.departureTime <= :end")
    List<Fahrt> fetchRecentFahrten(@Param("start") ZonedDateTime start, @Param("end") ZonedDateTime end);*/
}
