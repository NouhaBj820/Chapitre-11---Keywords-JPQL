package tn.esprit.autoloc.io;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;

@Component
public class SimpleRapport implements IRapport {

    @Override
    public String generer(Agence agence, double total) {
        StringBuilder sb = new StringBuilder();
        sb.append("Id :" + agence.getIdAgence() + ", Nom : " + agence.getNom() + ", Tel : " + agence.getTelephone() + "\n");
        sb.append("Total : " + total + "\n");
        return sb.toString();
    }
}
