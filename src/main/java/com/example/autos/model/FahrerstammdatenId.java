package com.example.autos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class FahrerstammdatenId implements Serializable {
    private static final long serialVersionUID = 3317586187321018114L;
    @NotNull
    @Column(name = "fahrerid", nullable = false)
    private Long fahrerid;

    @NotNull
    @Column(name = "stammdatenid", nullable = false)
    private Long stammdatenid;

    public Long getFahrerid() {
        return fahrerid;
    }

    public void setFahrerid(Long fahrerid) {
        this.fahrerid = fahrerid;
    }

    public Long getStammdatenid() {
        return stammdatenid;
    }

    public void setStammdatenid(Long stammdatenid) {
        this.stammdatenid = stammdatenid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        FahrerstammdatenId entity = (FahrerstammdatenId) o;
        return Objects.equals(this.stammdatenid, entity.stammdatenid) &&
                Objects.equals(this.fahrerid, entity.fahrerid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stammdatenid, fahrerid);
    }

}