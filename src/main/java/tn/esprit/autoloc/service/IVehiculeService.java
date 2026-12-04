package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre);
    void desaffecterVehicule(Long idVehicule);
    void affecterAgence(Long idVehicule, Long idAgence);
    void affecterEquipement(Long idVehicule, Long idEquipement);
    List<Vehicule> findByTarifMin(BigDecimal tarif);
    Vehicule findByImmatriculation(String immat);
    List<Vehicule> findByAgenceEffectifMin(int effectif);
    List<String> findAllMarques();
    List<Vehicule> findAboveAverageTarif();
    Vehicule ajouterVehiculeParDefaut();



}



