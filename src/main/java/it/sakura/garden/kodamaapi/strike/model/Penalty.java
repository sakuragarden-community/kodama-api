package it.sakura.garden.kodamaapi.strike.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Provvedimento applicato per una {@link Strike}. */
@Entity
@Table(name = "penalties")
public class Penalty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "strike_id", nullable = false)
    private Strike strike;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 16)
    private PenaltyType type;

    /** Durata in giorni; {@code null} se il provvedimento non ne ha una (es. un ban permanente). */
    @Column(name = "duration_days")
    private Integer durationDays;

    protected Penalty() {
        // richiesto da JPA
    }

    public Penalty(PenaltyType type, Integer durationDays) {
        this.type = type;
        this.durationDays = durationDays;
    }

    public Integer getId() {
        return id;
    }

    public Strike getStrike() {
        return strike;
    }

    void setStrike(Strike strike) {
        this.strike = strike;
    }

    public PenaltyType getType() {
        return type;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Penalty penalty && id != null && id.equals(penalty.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Penalty{id=%d, type=%s, durationDays=%s}".formatted(id, type, durationDays);
    }
}
