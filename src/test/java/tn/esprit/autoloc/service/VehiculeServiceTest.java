package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.*;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceTest {

    @Mock
    private IVehiculeRepository repository;

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IEquipementRepository equipementRepository;

    private VehiculeServiceImpl vehiculeService;

    @BeforeEach
    void setUp() {
        List<IOffreStrategy> strategies = List.of(
                new StandardOffreStrategy(),
                new WeekendOffreStrategy(),
                new LongueDureeOffreStrategy()
        );
        vehiculeService = new VehiculeServiceImpl(repository, agenceRepository, equipementRepository, strategies);
    }

    private Vehicule createSampleVehicule() {
        Vehicule v = new Vehicule();
        v.setImmatriculation("123-TN-456");
        v.setMarque("Renault");
        v.setModele("Clio");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.setTarifJournalier(new BigDecimal("100.00"));
        return v;
    }

    @Test
    void testCheckValidVehicule() {
        Vehicule v = createSampleVehicule();
        assertTrue(vehiculeService.check(v, true));
    }

    @Test
    void testCheckInvalidVehicule() {
        Vehicule v = new Vehicule();
        assertFalse(vehiculeService.check(v, true));
    }

    @Test
    void testCreateSuccess() {
        Vehicule v = createSampleVehicule();
        when(repository.save(any(Vehicule.class))).thenAnswer(invocation -> {
            Vehicule arg = invocation.getArgument(0);
            arg.setIdVehicule(1L);
            return arg;
        });

        Vehicule created = vehiculeService.create(v);
        assertNotNull(created);
        assertEquals(1L, created.getIdVehicule());
    }

    @Test
    void testFindByIdSuccess() {
        Vehicule v = createSampleVehicule();
        v.setIdVehicule(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(v));

        Vehicule found = vehiculeService.findById(1L);
        assertNotNull(found);
        assertEquals("Renault", found.getMarque());
    }

    @Test
    void testCalculTarifStandard() {
        Vehicule v = createSampleVehicule();
        double tarif = vehiculeService.calculTarif(v, 5, VehiculeOffre.STANDARD);
        assertEquals(500.0, tarif);
    }

    @Test
    void testCalculTarifWeekend() {
        Vehicule v = createSampleVehicule(); // 100 * 0.8 = 80 per day
        double tarif = vehiculeService.calculTarif(v, 2, VehiculeOffre.WEEKEND);
        assertEquals(160.0, tarif);
    }

    @Test
    void testCalculTarifLongueDureeBelowThreshold() {
        Vehicule v = createSampleVehicule(); // 100 * 0.75 = 75 per day * 10 = 750 (<= 2000)
        double tarif = vehiculeService.calculTarif(v, 10, VehiculeOffre.LONGUE_DUREE);
        assertEquals(750.0, tarif);
    }

    @Test
    void testCalculTarifLongueDureeAboveThreshold() {
        Vehicule v = createSampleVehicule(); // 100 * 0.75 = 75 per day * 40 = 3000 (> 2000 => 3000 * 0.95 = 2850)
        double tarif = vehiculeService.calculTarif(v, 40, VehiculeOffre.LONGUE_DUREE);
        assertEquals(2850.0, tarif);
    }

    @Test
    void testDesaffecterVehicule() {
        Vehicule v = createSampleVehicule();
        v.setIdVehicule(1L);
        v.setAgence(new Agence());
        when(repository.findById(1L)).thenReturn(Optional.of(v));

        vehiculeService.desaffecterVehicule(1L);
        assertNull(v.getAgence());
    }

    @Test
    void testAffecterAgence() {
        Vehicule v = createSampleVehicule();
        v.setIdVehicule(1L);
        Agence agence = new Agence();
        agence.setIdAgence(2L);

        when(repository.findById(1L)).thenReturn(Optional.of(v));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));

        vehiculeService.affecterAgence(1L, 2L);
        assertEquals(agence, v.getAgence());
    }

    @Test
    void testAffecterEquipement() {
        Vehicule v = createSampleVehicule();
        v.setIdVehicule(1L);
        Equipement eq = new Equipement();
        eq.setIdEquipement(3L);

        when(repository.findById(1L)).thenReturn(Optional.of(v));
        when(equipementRepository.findById(3L)).thenReturn(Optional.of(eq));

        vehiculeService.affecterEquipement(1L, 3L);
        assertTrue(v.getEquipements().contains(eq));
    }
}
