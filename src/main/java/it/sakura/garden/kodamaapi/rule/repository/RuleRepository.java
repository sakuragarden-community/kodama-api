package it.sakura.garden.kodamaapi.rule.repository;

import it.sakura.garden.kodamaapi.rule.model.Rule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/** Accesso alla persistenza per {@link Rule}. */
@Repository
public interface RuleRepository extends JpaRepository<Rule, Integer> {

    /**
     * Regole, fra quelle indicate, citate da almeno un'infrazione: non possono
     * essere eliminate senza perdere lo storico del log di moderazione.
     */
    @Query(value = "SELECT DISTINCT rule_id FROM strike_rules WHERE rule_id IN (:ids)", nativeQuery = true)
    List<Integer> findIdsReferencedByStrikes(Collection<Integer> ids);
}
