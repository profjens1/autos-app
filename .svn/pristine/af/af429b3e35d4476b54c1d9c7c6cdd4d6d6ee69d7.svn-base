package com.example.autos.service;

import com.example.autos.dto.FahrtDto;
import com.example.autos.model.Fahrt;
import com.example.autos.repository.FahrtRepository;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;



@Service
public class FahrtService {

    @Autowired
    private AutoService autoService;

    @Autowired
    private ZielService zielService;

    private final FahrtRepository fahrtRepository;

    public FahrtService(FahrtRepository fahrtRepository) {
        this.fahrtRepository = fahrtRepository;
    }
    public Page<Fahrt> findFahrtenByFilters(ZonedDateTime from, ZonedDateTime to, String dateField, Integer typ, Pageable pageable) {
        Specification<Fahrt> spec = (root, query, cb) -> {
            Path<ZonedDateTime> datePath = switch (dateField) {
                case "ankunftszeit" -> root.get("ankunftszeit");
                case "startzeit" -> root.get("startzeit");
                default -> throw new IllegalArgumentException("Unknown dateField: " + dateField);
            };

            Predicate datePredicate = cb.between(datePath, from, to);

            if (typ != null) {
                Predicate typPredicate = cb.equal(root.get("typ"), typ);
                return cb.and(datePredicate, typPredicate);
            } else {
                return datePredicate;
            }
        };

        return fahrtRepository.findAll(spec, pageable);
    }
    public Page<Fahrt> findFahrtenFiltered(ZonedDateTime from, ZonedDateTime to, String dateField, Integer typFahrt, Pageable pageable) {
        Specification<Fahrt> spec = (root, query, cb) -> {
            Predicate datePredicate = cb.between(root.get(dateField), from, to);
            if (typFahrt != null) {
                Predicate typPredicate = cb.equal(root.get("typ"), typFahrt);
                return cb.and(datePredicate, typPredicate);
            }
            return datePredicate;
        };
        return fahrtRepository.findAll(spec, pageable);
    }

    public Page<Fahrt> findFahrtenFiltered(ZonedDateTime from, ZonedDateTime to, String dateField, String typ, Pageable pageable) {
        Specification<Fahrt> spec = (root, query, cb) -> {
            Predicate datePredicate = cb.between(root.get(dateField), from, to);
            if (typ != null && !typ.isBlank()) {
                Predicate typPredicate = cb.equal(root.get("typ"), typ);
                return cb.and(datePredicate, typPredicate);
            }
            return datePredicate;
        };
        return fahrtRepository.findAll(spec, pageable);
    }

    public Page<Fahrt> findFahrtenByYear(ZonedDateTime from, ZonedDateTime to) {
        Pageable pageable = PageRequest.of(0, 50, Sort.by("startzeit").descending()); // adjust size/sort as needed
        return fahrtRepository.findByStartzeitBetween(from, to, pageable);
    }
    public List<Fahrt> findFahrtenFiltered(ZonedDateTime from, ZonedDateTime to, String dateField) {
        // Verwende die bestehende Methode, aber ohne Pageable
        return findFahrtenByDateFieldBetween(from, to, dateField, Pageable.unpaged()).getContent();
    }

    public Page<Fahrt> findFahrtenByDateFieldBetween(ZonedDateTime from, ZonedDateTime to, String dateField, Pageable pageable) {
        Specification<Fahrt> spec = (root, query, cb) -> {
            Path<ZonedDateTime> fieldPath;

            switch (dateField) {
                case "ankunftszeit" -> fieldPath = root.get("ankunftszeit");
                case "startzeit" -> fieldPath = root.get("startzeit");
                default -> throw new IllegalArgumentException("Unbekanntes Datumsfeld: " + dateField);
            }

            Predicate fromPredicate = cb.greaterThanOrEqualTo(fieldPath, from);
            Predicate toPredicate = cb.lessThanOrEqualTo(fieldPath, to);

            return cb.and(fromPredicate, toPredicate);
        };

        return fahrtRepository.findAll(spec, pageable);
    }
    public List<Fahrt> findAllByYearAndTyp(int year, Integer typ) {
        ZonedDateTime from = ZonedDateTime.of(LocalDate.of(year, 1, 1), LocalTime.MIN, ZoneId.systemDefault());
        ZonedDateTime to = ZonedDateTime.of(LocalDate.of(year, 12, 31), LocalTime.MAX, ZoneId.systemDefault());

        if (typ != null) {
            return fahrtRepository.findByStartzeitBetweenAndTyp(from, to, typ);
        } else {
            return fahrtRepository.findByStartzeitBetween(from, to);
        }
    }
    public Fahrt saveFahrt(Fahrt fahrt) {
        return fahrtRepository.save(fahrt);
    }
    public List<Integer> findDistinctYears() {
        return fahrtRepository.findDistinctYears();
    }
    public List<Fahrt> fetchRecentFahrten(ZonedDateTime from, ZonedDateTime to) {
        Specification<Fahrt> spec = (root, query, cb) ->
                cb.between(root.get("startzeit"), from, to);

        Sort sort = Sort.by(Sort.Direction.DESC, "startzeit");

        return fahrtRepository.findAll(spec, sort);
    }

    public void save(@Valid FahrtDto dto) {
        Fahrt fahrt = new Fahrt();
        fahrt.setId(dto.getId());
        fahrt.setAnlass(dto.getAnlass());
        fahrt.setKmStart(dto.getKmStart());
        fahrt.setKmEnde(dto.getKmEnde());

        if (dto.getKmStart() != null && dto.getKmEnde() != null) {
            fahrt.setKmGesamt(dto.getKmEnde() - dto.getKmStart());
        }

        ZoneId zone = ZoneId.systemDefault();
        if (dto.getStartzeit() != null) {
            fahrt.setStartzeit(dto.getStartzeit().atZone(zone));
        }
        if (dto.getAnkunftszeit() != null) {
            fahrt.setAnkunftszeit(dto.getAnkunftszeit().atZone(zone));
        }

        fahrt.setTyp(dto.getTyp());

        if (dto.getAutoId() != null) {
            fahrt.setAuto(autoService.findById(dto.getAutoId())
                    .orElseThrow(() -> new IllegalArgumentException("Auto nicht gefunden")));
        }

        if (dto.getZielId() != null) {
            fahrt.setZiel(zielService.findById(dto.getZielId())
                    .orElseThrow(() -> new IllegalArgumentException("Ziel nicht gefunden")));
        }

        fahrtRepository.save(fahrt);
    }


    public List<Fahrt> findAllByYearAndTyp(ZonedDateTime from, ZonedDateTime to, Integer typ) {
        if (typ != null) {
            return fahrtRepository.findByStartzeitBetweenAndTyp(from, to, typ);
        } else {
            return fahrtRepository.findByStartzeitBetween(from, to);
        }
    }
    public Fahrt findById(Long id) {
        return fahrtRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fahrt mit ID " + id + " nicht gefunden"));
    }

}
