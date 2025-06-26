package com.example.autos.model;

import jakarta.persistence.*;

@Entity
@Table(name = "stammdaten")
public class Stammdaten {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "stammdaten_id_gen")
    @SequenceGenerator(name = "stammdaten_id_gen", sequenceName = "stammdaten_seq", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "hausnummer", length = Integer.MAX_VALUE)
    private String hausnummer;

    @Column(name = "ort", length = Integer.MAX_VALUE)
    private String ort;

    @Column(name = "plz")
    private Long plz;

    @Column(name = "strasse", length = Integer.MAX_VALUE)
    private String strasse;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHausnummer() {
        return hausnummer;
    }

    public void setHausnummer(String hausnummer) {
        this.hausnummer = hausnummer;
    }

    public String getOrt() {
        return ort;
    }

    public void setOrt(String ort) {
        this.ort = ort;
    }

    public Long getPlz() {
        return plz;
    }

    public void setPlz(Long plz) {
        this.plz = plz;
    }

    public String getStrasse() {
        return strasse;
    }

    public void setStrasse(String strasse) {
        this.strasse = strasse;
    }

}