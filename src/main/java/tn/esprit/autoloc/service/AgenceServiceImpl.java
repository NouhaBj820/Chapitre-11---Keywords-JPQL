package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultiChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.IRapport;
import tn.esprit.autoloc.repository.AgenceNbVehiculesDTO;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long> implements IAgenceService, ISimulationService {

    private final IAgenceRepository agenceRepository;
    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;
    private final IRapport rapport;

    public AgenceServiceImpl(IAgenceRepository agenceRepository,
                             IVehiculeService vehiculeService,
                             IEmployeService employeService,
                             IRapport rapport) {
        super(agenceRepository);
        this.agenceRepository = agenceRepository;
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
        this.rapport = rapport;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence entity) {
        return entity.getIdAgence();
    }

    @Override
    protected void setFields(Agence target, Agence source) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        if (agence == null) {
            return false;
        }
        if (isNew && agence.getIdAgence() != null) {
            return false;
        }
        return Utils.isNotEmpty(agence.getNom()) && Utils.isNotEmpty(agence.getVille());
    }

    @Override
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);
        return agence.getVehicules() != null && !agence.getVehicules().isEmpty();
    }

    @Override
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        double total = 0;

        if (agence.getVehicules() != null) {
            for (Vehicule vehicule : agence.getVehicules()) {
                total += vehiculeService.calculTarif(vehicule, nbJours, offre);
            }
        }

        return rapport.generer(agence, total);
    }

    @Override
    @Transactional
    public Agence updateAgenceAvecEmployes(Long idAgence, List<Employe> nouveauxEmployes) {
        Agence agence = findById(idAgence);
        // 1. Mettre à jour d'abord l'agence
        agenceRepository.save(agence);

        // 2. Utiliser le service des employés pour insérer les employés
        if (nouveauxEmployes != null) {
            for (Employe employe : nouveauxEmployes) {
                employe.setAgence(agence);
                employeService.create(employe);
            }
            // 3. Mettre à jour l'effectif avec la taille de la liste
            int nouvelEffectif = (agence.getEffectif() != null ? agence.getEffectif() : 0) + nouveauxEmployes.size();
            agence.setEffectif(nouvelEffectif);
            agenceRepository.save(agence);
        }

        return agence;
    }

    // Q4 : une seule agence, 404 si aucune, 409 si plusieurs
    @Override
    public Agence findByNom(String nom) {
        List<Agence> list = agenceRepository.findByNom(nom);
        if (list.isEmpty()) {
            throw new ResourceNotFoundException(getEntityName(), "Nom", nom);
        }
        if (list.size() > 1) {
            throw new MultiChoicesException(getEntityName(), "Nom", nom);
        }
        return list.get(0);
    }

    // Q6
    @Override
    public List<Agence> findByAdresse(String adresse) {
        return agenceRepository.findByAdresseContainingIgnoreCase(adresse);
    }

    @Override
    public List<AgenceNbVehiculesDTO> findAgencesAvecNbVehicules() {
        return agenceRepository.findAgencesAvecNbVehicules();
    }
}