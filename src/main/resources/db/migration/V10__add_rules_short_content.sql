-- Campo "short_content" di Rule: versione breve della regola (max 60
-- caratteri), usata dove il testo completo non entra, come le voci delle
-- select di Discord. Nullable per le regole già presenti: viene valorizzato
-- dalla successiva sincronizzazione del set (/setup entity:rules).
ALTER TABLE rules
    ADD COLUMN short_content VARCHAR(60);
