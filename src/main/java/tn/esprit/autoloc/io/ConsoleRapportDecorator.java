package tn.esprit.autoloc.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;

@Component
@Primary
public class ConsoleRapportDecorator implements IRapport {

    private static final Logger log = LoggerFactory.getLogger(ConsoleRapportDecorator.class);

    private final IRapport rapport;

    public ConsoleRapportDecorator(SimpleRapport simpleRapport) {
        this.rapport = simpleRapport;
    }

    @Override
    public String generer(Agence agence, double total) {
        log.info("=== Rapport Agence ===");
        log.info("Id : {}, Nom : {}, Tel : {}", agence.getIdAgence(), agence.getNom(), agence.getTelephone());
        log.info("======================");

        return "Total : " + total + "\n";
    }

    public IRapport getRapport() {
        return rapport;
    }
}

