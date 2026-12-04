package tn.esprit.autoloc.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.AgenceNbVehiculesDTO;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.ISimulationService;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

@RestController
@RequestMapping("/agences")
public class AgenceController {

    private final IAgenceService agenceService;
    private final ISimulationService simulationService;
    private final AgenceMapper agenceMapper;

    public AgenceController(IAgenceService agenceService,
                            ISimulationService simulationService,
                            AgenceMapper agenceMapper) {
        this.agenceService = agenceService;
        this.simulationService = simulationService;
        this.agenceMapper = agenceMapper;
    }

    @GetMapping
    public List<Agence> findAll() {
        return agenceService.findAll();
    }

    @GetMapping("/{id}")
    public Agence findById(@PathVariable Long id) {
        return agenceService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Agence> create(@RequestBody Agence agence) {
        Agence created = agenceService.create(agence);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Agence update(@PathVariable Long id, @RequestBody Agence agence) {
        return agenceService.update(id, agence);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/has-vehicules")
    public ResponseEntity<Boolean> hasVehicules(@PathVariable Long id) {
        return ResponseEntity.ok(agenceService.hasVehicules(id));
    }

    @GetMapping("/{id}/simuler")
    public String simuler(@PathVariable Long id,
            @RequestParam int jours,
            @RequestParam tn.esprit.autoloc.calcul.VehiculeOffre offre) {
        Agence agence = agenceService.findById(id);
        return simulationService.simuler(agence, jours, offre);
    }
    @PostMapping("/findByNom")
    public AgenceDto findByNom(@RequestParam String nom) {
        return agenceMapper.toDto(agenceService.findByNom(nom));
    }

    @GetMapping("/findByAdresse")
    public List<AgenceDto> findByAdresse(@RequestParam String adresse) {
        return agenceService.findByAdresse(adresse).stream()
                .map(agenceMapper::toDto)
                .toList();
    }
    @PutMapping("/{id}/employes")
    public Agence updateAgenceAvecEmployes(@PathVariable Long id, @RequestBody List<tn.esprit.autoloc.domain.Employe> employes) {
        return agenceService.updateAgenceAvecEmployes(id, employes);
    }

    @GetMapping("/nb-vehicules")
    public List<AgenceNbVehiculesDTO> getAgencesAvecNbVehicules() {
        return agenceService.findAgencesAvecNbVehicules();
    }
}
