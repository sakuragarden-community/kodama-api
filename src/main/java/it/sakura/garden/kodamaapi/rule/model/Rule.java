package it.sakura.garden.kodamaapi.rule.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Regola di un {@link RuleSet}: un articolo, con {@code article} numerico (es.
 * {@code "1"}), o un comma che dipende da un articolo, con {@code article}
 * alfabetico (es. {@code "a"}).
 *
 * <p>La dipendenza del comma dall'articolo padre è registrata nella tabella
 * {@code rule_relations} (padre, figlio), non in una colonna di {@code rules}.
 */
@Entity
@Table(name = "rules")
public class Rule {

    public static final int SHORT_CONTENT_MAX_LENGTH = 60;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rule_set_id", nullable = false)
    private RuleSet ruleSet;

    /** Numero dell'articolo o lettera del comma, senza quello del padre. */
    @Column(name = "article", nullable = false, length = 10)
    private String article;

    /** Testo markdown della regola. */
    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    /** Versione breve della regola, max {@value #SHORT_CONTENT_MAX_LENGTH} caratteri. */
    @Column(name = "short_content", length = SHORT_CONTENT_MAX_LENGTH)
    private String shortContent;

    /** Articolo da cui dipende il comma; {@code null} per un articolo. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinTable(name = "rule_relations",
            joinColumns = @JoinColumn(name = "child_rule_id"),
            inverseJoinColumns = @JoinColumn(name = "parent_rule_id"))
    private Rule parent;

    protected Rule() {
        // richiesto da JPA
    }

    public Rule(RuleSet ruleSet, String article, String content, String shortContent, Rule parent) {
        this.ruleSet = ruleSet;
        this.article = article;
        this.content = content;
        this.shortContent = shortContent;
        this.parent = parent;
    }

    public Integer getId() {
        return id;
    }

    public RuleSet getRuleSet() {
        return ruleSet;
    }

    public String getArticle() {
        return article;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getShortContent() {
        return shortContent;
    }

    public void setShortContent(String shortContent) {
        this.shortContent = shortContent;
    }

    public Rule getParent() {
        return parent;
    }

    /** Riferimento completo, con l'articolo del padre per i commi: es. {@code "1"} o {@code "1a"}. */
    public String getReference() {
        return parent == null ? article : parent.getArticle() + article;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Rule rule && id != null && id.equals(rule.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Rule{id=%d, article='%s'}".formatted(id, article);
    }
}
