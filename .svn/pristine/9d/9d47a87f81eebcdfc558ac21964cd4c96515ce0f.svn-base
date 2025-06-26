package com.example.autos.model;

import com.example.autos.model.Ziele;
import jakarta.persistence.*;

import java.time.ZonedDateTime;

@Entity
@Table(name = "fahrt")
public class Fahrt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String anlass;
    @Column(name = "kmstart") // statt km_ende
    private Integer kmStart;
    @Column(name = "kmende") // statt km_ende
    private Integer kmEnde;
    @Column(name = "kmgesamt") // statt km_ende
    private Integer kmGesamt;
    @Column(name = "startzeit", columnDefinition = "timestamptz")
    private ZonedDateTime startzeit;

    @Column(name = "ankunftszeit", columnDefinition = "timestamptz")
    private ZonedDateTime ankunftszeit;
    @Column(name = "typ")
    private Integer typ;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auto_id", nullable = true)  // ← sorgt dafür, dass Spalte "ziel_id" erzeugt wird)
    private Auto auto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ziel_id", nullable = true)  // ← sorgt dafür, dass Spalte "ziel_id" erzeugt wird
    private Ziele ziel;


    // Getter und Setter
    public Integer getTyp() { return typ; }
    public void setTyp(Integer typ) { this.typ = typ; }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAnlass() {
        return anlass;
    }

    public void setAnlass(String anlass) {
        this.anlass = anlass;
    }

    public Integer getKmStart() {
        return kmStart;
    }

    public void setKmStart(Integer kmStart) {
        this.kmStart = kmStart;
    }

    public Integer getKmEnde() {
        return kmEnde;
    }

    public void setKmEnde(Integer kmEnde) {
        this.kmEnde = kmEnde;
    }

    public Integer getKmGesamt() {
        return kmGesamt;
    }

    public void setKmGesamt(Integer kmGesamt) {
        this.kmGesamt = kmGesamt;
    }

    public ZonedDateTime getStartzeit() {
        return startzeit;
    }

    public void setStartzeit(ZonedDateTime startzeit) {
        this.startzeit = startzeit;
    }

    public ZonedDateTime getAnkunftszeit() {
        return ankunftszeit;
    }

    public void setAnkunftszeit(ZonedDateTime ankunftszeit) {
        this.ankunftszeit = ankunftszeit;
    }


    public Auto getAuto() {
        return auto;
    }

    public void setAuto(Auto auto) {
        this.auto = auto;
    }

    public Ziele getZiel() {
        return ziel;
    }

    public void setZiel(Ziele ziel) {
        this.ziel = ziel;
    }
}
