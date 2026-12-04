package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component("longueDureeOffreStrategy")
public class LongueDureeOffreStrategy implements IOffreStrategy {

    @Override
    public VehiculeOffre getOffre() {
        return VehiculeOffre.LONGUE_DUREE;
    }

    @Override
    public double calculer(Vehicule vehicule, int nbJours) {
        var tarifJournalier = vehicule.getTarifJournalier().doubleValue();
        tarifJournalier *= 0.75;
        var total = tarifJournalier * nbJours;
        if (total > 2000) {
            total *= 0.95;
        }
        return total;
    }
}
