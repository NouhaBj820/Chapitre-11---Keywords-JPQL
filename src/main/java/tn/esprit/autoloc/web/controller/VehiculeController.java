package tn.esprit.autoloc.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;

@RestController
@RequestMapping("/vehicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    public VehiculeController(IVehiculeService vehiculeService) {
        this.vehiculeService = vehiculeService;
    }

    @GetMapping
    public List<Vehicule> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    public Vehicule findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Vehicule> create(@RequestBody Vehicule vehicule) {
        Vehicule created = vehiculeService.create(vehicule);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Vehicule update(@PathVariable Long id, @RequestBody Vehicule vehicule) {
        return vehiculeService.update(id, vehicule);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/desaffecter")
    public ResponseEntity<Void> desaffecter(@PathVariable Long id) {
        vehiculeService.desaffecterVehicule(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{idVehicule}/affecter-agence/{idAgence}")
    public ResponseEntity<Void> affecterAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        vehiculeService.affecterAgence(idVehicule, idAgence);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{idVehicule}/affecter-equipement/{idEquipement}")
    public ResponseEntity<Void> affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        vehiculeService.affecterEquipement(idVehicule, idEquipement);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/tarif-min")
    public List<Vehicule> findByTarifMin(@RequestParam java.math.BigDecimal tarif) {
        return vehiculeService.findByTarifMin(tarif);
    }

    @GetMapping("/immatriculation/{immat}")
    public Vehicule getByImmatriculation(@PathVariable String immat) {
        return vehiculeService.findByImmatriculation(immat);
    }

    @GetMapping("/effectif")
    public List<Vehicule> getByEffectifAgence(@RequestParam int min) {
        return vehiculeService.findByAgenceEffectifMin(min);
    }

    @GetMapping("/marques")
    public List<String> getMarques() {
        return vehiculeService.findAllMarques();
    }

    @GetMapping("/au-dessus-moyenne")
    public List<Vehicule> getAboveAverage() {
        return vehiculeService.findAboveAverageTarif();
    }

    @PostMapping("/defaut")
    public Vehicule ajouterVehiculeParDefaut() {
        return vehiculeService.ajouterVehiculeParDefaut();
    }

}

