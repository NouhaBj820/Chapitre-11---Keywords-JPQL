package tn.esprit.autoloc.calcul;

import tn.esprit.autoloc.domain.Vehicule;

public interface IOffreStrategy {
    VehiculeOffre getOffre();
    double calculer(Vehicule vehicule, int nbJours);
}
