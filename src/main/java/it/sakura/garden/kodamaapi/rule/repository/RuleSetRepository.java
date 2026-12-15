package it.sakura.garden.kodamaapi.rule.repository;

import it.sakura.garden.kodamaapi.rule.model.RuleSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Accesso alla persistenza per {@link RuleSet}. */
@Repository
public interface RuleSetRepository extends JpaRepository<RuleSet, Integer> {

    Optional<RuleSet> findByCode(String code);
}
