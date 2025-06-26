package com.example.autos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.NotBlank;

import java.time.LocalDateTime;

public class FahrtDto {
    private Long id;
    @NotBlank(message = "Anlass darf nicht leer sein")
    private String anlass;

    @NotNull(message = "Kilometerstand (Start) ist erforderlich")
    @Min(value = 0, message = "Km-Start darf nicht negativ sein")
    private Integer kmStart;

    @NotNull(message = "Kilometerstand (Ende) ist erforderlich")
    @Min(value = 0, message = "Km-Ende darf nicht negativ sein")
    private Integer kmEnde;

    private Integer kmGesamt; // optional berechnet?

    @NotNull(message = "Startzeit ist erforderlich")
    private LocalDateTime startzeit;

    private LocalDateTime ankunftszeit;

    @NotNull(message = "Ein Auto muss ausgewählt werden")
    private Long autoId;

    private Long zielId; // optional

    private Integer typ;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getTyp() {return typ;}
    public void setTyp(Integer typ) {this.typ = typ;    }

    public String getAnlass() { return anlass; }
    public void setAnlass(String anlass) { this.anlass = anlass; }

    public Integer getKmStart() { return kmStart; }
    public void setKmStart(Integer kmStart) { this.kmStart = kmStart; }

    public Integer getKmEnde() { return kmEnde; }
    public void setKmEnde(Integer kmEnde) { this.kmEnde = kmEnde; }

    public Integer getKmGesamt() { return kmGesamt; }
    public void setKmGesamt(Integer kmGesamt) { this.kmGesamt = kmGesamt; }

    public LocalDateTime getStartzeit() { return startzeit; }
    public void setStartzeit(LocalDateTime startzeit) { this.startzeit = startzeit; }

    public LocalDateTime getAnkunftszeit() { return ankunftszeit; }
    public void setAnkunftszeit(LocalDateTime ankunftszeit) { this.ankunftszeit = ankunftszeit; }

    public Long getAutoId() { return autoId; }
    public void setAutoId(Long autoId) { this.autoId = autoId; }

    public Long getZielId() { return zielId; }
    public void setZielId(Long zielId) { this.zielId = zielId; }
}
