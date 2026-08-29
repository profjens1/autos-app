package com.example.autos.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Beleg zu einem Fahrzeug: Rechnung, Gebuehrenbescheid, Versicherungsschein,
 * Steuerbescheid, Werkstattauftrag, Zulassungsunterlage.
 *
 * Die Tabelle existierte bereits in der Datenbank, bevor es diese Entity gab.
 * Alle Spalten sind deshalb explizit gemappt, damit ddl-auto=update die
 * bestehende Struktur nicht veraendert.
 */
@Entity
@Table(name = "fahrzeugbeleg")
public class Fahrzeugbeleg {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auto_id")
    private Auto auto;

    /**
     * Kennzeichen wie es auf dem Beleg steht. Kann vom aktuellen Kennzeichen
     * des Fahrzeugs abweichen, etwa bei Belegen von vor einer Umschreibung.
     */
    @Column(name = "kennzeichen", length = Integer.MAX_VALUE)
    private String kennzeichen;

    @Column(name = "belegdatum", nullable = false)
    private LocalDate belegdatum;

    @Column(name = "belegart", nullable = false, length = Integer.MAX_VALUE)
    private String belegart;

    @Column(name = "firma", length = Integer.MAX_VALUE)
    private String firma;

    @Column(name = "belegnummer", length = Integer.MAX_VALUE)
    private String belegnummer;

    @Column(name = "rechnungsnummer", length = Integer.MAX_VALUE)
    private String rechnungsnummer;

    @Column(name = "km_stand")
    private Integer kmStand;

    @Column(name = "netto", precision = 10, scale = 2)
    private BigDecimal netto;

    /**
     * Umsatzsteuer. Bewusst NULL bei Versicherungsbeitraegen: dort faellt
     * Versicherungsteuer an, keine Umsatzsteuer. In diesen Faellen gilt
     * netto + mwst != brutto, die Aufschluesselung steht in der Bemerkung.
     */
    @Column(name = "mwst", precision = 10, scale = 2)
    private BigDecimal mwst;

    @Column(name = "brutto", precision = 10, scale = 2)
    private BigDecimal brutto;

    @Column(name = "zahlungsart", length = Integer.MAX_VALUE)
    private String zahlungsart;

    @Column(name = "leistungen", length = Integer.MAX_VALUE)
    private String leistungen;

    @Column(name = "bemerkung", length = Integer.MAX_VALUE)
    private String bemerkung;

    /**
     * Dateiname der hinterlegten PDF. Mehrere Dateien sind mit " + " getrennt,
     * etwa wenn Rechnung und Kartenbeleg getrennt gescannt wurden.
     */
    @Column(name = "pdf_datei", length = Integer.MAX_VALUE)
    private String pdfDatei;

    @Column(name = "erfasst_am", columnDefinition = "timestamptz", insertable = false, updatable = false)
    private ZonedDateTime erfasstAm;

    /** Zerlegt pdf_datei in die einzelnen Dateinamen. */
    @Transient
    public List<String> getPdfDateien() {
        List<String> dateien = new ArrayList<>();
        if (pdfDatei == null || pdfDatei.isBlank()) {
            return dateien;
        }
        for (String teil : pdfDatei.split("\\+")) {
            String name = teil.trim();
            if (!name.isEmpty()) {
                dateien.add(name);
            }
        }
        return dateien;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Auto getAuto() { return auto; }
    public void setAuto(Auto auto) { this.auto = auto; }

    public String getKennzeichen() { return kennzeichen; }
    public void setKennzeichen(String kennzeichen) { this.kennzeichen = kennzeichen; }

    public LocalDate getBelegdatum() { return belegdatum; }
    public void setBelegdatum(LocalDate belegdatum) { this.belegdatum = belegdatum; }

    public String getBelegart() { return belegart; }
    public void setBelegart(String belegart) { this.belegart = belegart; }

    public String getFirma() { return firma; }
    public void setFirma(String firma) { this.firma = firma; }

    public String getBelegnummer() { return belegnummer; }
    public void setBelegnummer(String belegnummer) { this.belegnummer = belegnummer; }

    public String getRechnungsnummer() { return rechnungsnummer; }
    public void setRechnungsnummer(String rechnungsnummer) { this.rechnungsnummer = rechnungsnummer; }

    public Integer getKmStand() { return kmStand; }
    public void setKmStand(Integer kmStand) { this.kmStand = kmStand; }

    public BigDecimal getNetto() { return netto; }
    public void setNetto(BigDecimal netto) { this.netto = netto; }

    public BigDecimal getMwst() { return mwst; }
    public void setMwst(BigDecimal mwst) { this.mwst = mwst; }

    public BigDecimal getBrutto() { return brutto; }
    public void setBrutto(BigDecimal brutto) { this.brutto = brutto; }

    public String getZahlungsart() { return zahlungsart; }
    public void setZahlungsart(String zahlungsart) { this.zahlungsart = zahlungsart; }

    public String getLeistungen() { return leistungen; }
    public void setLeistungen(String leistungen) { this.leistungen = leistungen; }

    public String getBemerkung() { return bemerkung; }
    public void setBemerkung(String bemerkung) { this.bemerkung = bemerkung; }

    public String getPdfDatei() { return pdfDatei; }
    public void setPdfDatei(String pdfDatei) { this.pdfDatei = pdfDatei; }

    public ZonedDateTime getErfasstAm() { return erfasstAm; }
}
