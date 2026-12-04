package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.MultiChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceNbVehiculesDTO;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BasicAgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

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
    public Agence create(Agence agence) {
        if (agence.getIdAgence() != null) {
            throw new IllegalArgumentException("L'identifiant doit être null pour une création");
        }
        if (!check(agence, true)) {
            throw new IllegalArgumentException("Les données de l'agence ne sont pas valides");
        }
        return agenceRepository.save(agence);
    }

    @Override
    public Agence findById(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", String.valueOf(id)));
    }

    @Override
    public List<Agence> findAll() {
        return agenceRepository.findAll();
    }

    @Override
    public Agence update(Long id, Agence agence) {
        Agence existing = findById(id);
        if (!check(agence, false)) {
            throw new IllegalArgumentException("Les données de l'agence ne sont pas valides");
        }
        existing.setNom(agence.getNom());
        existing.setVille(agence.getVille());
        existing.setAdresse(agence.getAdresse());
        existing.setTelephone(agence.getTelephone());
        return agenceRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", String.valueOf(id));
        }
        agenceRepository.deleteById(id);
    }

    @Override
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);
        return agence.getVehicules() != null && !agence.getVehicules().isEmpty();
    }

    @Override
    public Agence updateAgenceAvecEmployes(Long idAgence, List<Employe> employes) {
        throw new UnsupportedOperationException("Non supporté dans BasicAgenceServiceImpl");
    }

    @Override
    public Agence findByNom(String nom) {
        List<Agence> list = agenceRepository.findByNom(nom);
        if (list.isEmpty()) {
            throw new ResourceNotFoundException("Agence", "Nom", nom);
        }
        if (list.size() > 1) {
            throw new MultiChoicesException("Agence", "Nom", nom);
        }
        return list.get(0);
    }

    @Override
    public List<Agence> findByAdresse(String adresse) {
        return agenceRepository.findByAdresseContainingIgnoreCase(adresse);
    }

    // ===== Q15 : AJOUTÉ =====
    @Override
    public List<AgenceNbVehiculesDTO> findAgencesAvecNbVehicules() {
        return agenceRepository.findAgencesAvecNbVehicules();
    }
}