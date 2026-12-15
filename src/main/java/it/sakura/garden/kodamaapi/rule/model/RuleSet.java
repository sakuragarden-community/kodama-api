package it.sakura.garden.kodamaapi.rule.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Set di regole pubblicato in un canale dedicato del server (es. "Regole
 * Fondamentali di Condotta"), identificato univocamente dal proprio
 * {@code code}: la chiave del set in {@code rules.json} del bot, con cui viene
 * sincronizzato senza doverne conoscere l'id.
 */
@Entity
@Table(name = "rule_sets")
public class RuleSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** Ordine del set rispetto agli altri, es. nelle select del bot. */
    @Column(name = "position", nullable = false)
    private int position;

    /**
     * Articoli e commi del set. Lato inverso della relazione: inserimenti ed
     * eliminazioni passano dal repository delle regole, l'elenco va tenuto
     * allineato a mano.
     */
    @OneToMany(mappedBy = "ruleSet")
    private List<Rule> rules = new ArrayList<>();

    protected RuleSet() {
        // richiesto da JPA
    }

    public RuleSet(String code, String name, int position) {
        this.code = code;
        this.name = name;
        this.position = position;
    }

    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public List<Rule> getRules() {
        return rules;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof RuleSet ruleSet && Objects.equals(code, ruleSet.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }

    @Override
    public String toString() {
        return "RuleSet{id=%d, code='%s'}".formatted(id, code);
    }
}
