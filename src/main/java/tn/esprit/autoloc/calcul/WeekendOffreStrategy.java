package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component("weekendOffreStrategy")
public class WeekendOffreStrategy implements IOffreStrategy {

    @Override
    public VehiculeOffre getOffre() {
        return VehiculeOffre.WEEKEND;
    }

    @Override
    public double calculer(Vehicule vehicule, int nbJours) {
        var tarifJournalier = vehicule.getTarifJournalier().doubleValue();
        tarifJournalier *= 0.8;
        return tarifJournalier * nbJours;
    }
}
