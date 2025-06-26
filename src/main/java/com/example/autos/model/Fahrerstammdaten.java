package com.example.autos.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "fahrerstammdaten")
public class Fahrerstammdaten {
    @EmbeddedId
    private FahrerstammdatenId id;

    @MapsId("fahrerid")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "fahrerid", nullable = false)
    private Fahrer fahrerid;

    public FahrerstammdatenId getId() {
        return id;
    }

    public void setId(FahrerstammdatenId id) {
        this.id = id;
    }

    public Fahrer getFahrerid() {
        return fahrerid;
    }

    public void setFahrerid(Fahrer fahrerid) {
        this.fahrerid = fahrerid;
    }

}