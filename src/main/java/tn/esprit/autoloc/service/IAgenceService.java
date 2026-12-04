package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.AgenceNbVehiculesDTO;

import java.util.List;

public interface IAgenceService extends IGenericService<Agence, Long> {
    boolean hasVehicules(Long id);
    Agence updateAgenceAvecEmployes(Long idAgence, List<Employe> employes);
    Agence findByNom(String nom);
    List<Agence> findByAdresse(String adresse);
    List<AgenceNbVehiculesDTO> findAgencesAvecNbVehicules();

}



