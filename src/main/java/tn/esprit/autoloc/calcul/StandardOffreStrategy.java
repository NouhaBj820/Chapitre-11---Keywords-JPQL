package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component("standardOffreStrategy")
public class StandardOffreStrategy implements IOffreStrategy {

    @Override
    public VehiculeOffre getOffre() {
        return VehiculeOffre.STANDARD;
    }

    @Override
    public double calculer(Vehicule vehicule, int nbJours) {
        var tarifJournalier = vehicule.getTarifJournalier().doubleValue();
        return tarifJournalier * nbJours;
    }
}
