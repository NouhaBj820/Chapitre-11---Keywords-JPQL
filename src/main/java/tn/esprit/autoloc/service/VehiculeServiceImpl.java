package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.IOffreStrategy;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final Map<VehiculeOffre, IOffreStrategy> strategies = new EnumMap<>(VehiculeOffre.class);

    public VehiculeServiceImpl(IVehiculeRepository repository,
                               IAgenceRepository agenceRepository,
                               IEquipementRepository equipementRepository,
                               List<IOffreStrategy> strategyList) {
        super(repository);
        this.agenceRepository = agenceRepository;
        this.equipementRepository = equipementRepository;
        if (strategyList != null) {
            for (IOffreStrategy strategy : strategyList) {
                this.strategies.put(strategy.getOffre(), strategy);
            }
        }
    }

    @Override
    protected String getEntityName() {
        return "Vehicule";
    }

    @Override
    protected Long getId(Vehicule entity) {
        return entity.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule target, Vehicule source) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        target.setAgence(source.getAgence());
    }

    @Override
    public boolean check(Vehicule entity, boolean isNew) {
        if (entity == null) {
            return false;
        }
        if (isNew && entity.getIdVehicule() != null) {
            return false;
        }
        return Utils.isNotEmpty(entity.getImmatriculation()) &&
                Utils.isNotEmpty(entity.getMarque()) &&
                Utils.isNotEmpty(entity.getModele()) &&
                entity.getCategorie() != null &&
                entity.getTarifJournalier() != null &&
                entity.getStatut() != null;
    }

    @Override
    public double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre) {
        if (vehicule == null || vehicule.getTarifJournalier() == null) {
            return 0.0;
        }

        if (offre == null) {
            offre = VehiculeOffre.STANDARD;
        }

        IOffreStrategy strategy = strategies.get(offre);
        if (strategy != null) {
            return strategy.calculer(vehicule, nbJours);
        }

        return vehicule.getTarifJournalier().doubleValue() * nbJours;
    }

    @Override
    @Transactional
    public void desaffecterVehicule(Long idVehicule) {
        Vehicule vehicule = findById(idVehicule);
        vehicule.setAgence(null);
    }

    @Override
    @Transactional
    public void affecterAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = findById(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new tn.esprit.autoloc.exception.ResourceNotFoundException("Agence", String.valueOf(idAgence)));
        vehicule.setAgence(agence);
    }

    @Override
    @Transactional
    public void affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findById(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new tn.esprit.autoloc.exception.ResourceNotFoundException("Equipement", String.valueOf(idEquipement)));
        vehicule.getEquipements().add(equipement);
    }

    @Override
    public List<Vehicule> findByTarifMin(java.math.BigDecimal tarif) {
        return ((IVehiculeRepository) repository).findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarif);
    }

    private IVehiculeRepository getRepository() {
        return (IVehiculeRepository) repository;
    }

    @Override
    public Vehicule findByImmatriculation(String immat) {
        return getRepository().findByImmatriculationJpql(immat)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), "Immatriculation", immat));
    }

    @Override
    public List<Vehicule> findByAgenceEffectifMin(int effectif) {
        return getRepository().findByAgenceEffectifMin(effectif);
    }
    @Override
    public List<String> findAllMarques() {
        return getRepository().findAllMarques();
    }

    @Override
    public List<Vehicule> findAboveAverageTarif() {
        return getRepository().findAboveAverageTarif();
    }

    @Override
    public Vehicule ajouterVehiculeParDefaut() {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("DEF-" + LocalDate.now());   // ex : DEF-2026-12-04
        vehicule.setMarque("Par défaut");
        vehicule.setModele("Par défaut");
        vehicule.setTarifJournalier(BigDecimal.ZERO);
        return getRepository().save(vehicule);
    }



}
