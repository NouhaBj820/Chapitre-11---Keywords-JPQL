package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.IRapport;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgenceServiceTest {

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IVehiculeService vehiculeService;

    @Mock
    private IEmployeService employeService;

    @Mock
    private IRapport rapport;

    private AgenceServiceImpl agenceService;

    @BeforeEach
    void setUp() {
        agenceService = new AgenceServiceImpl(agenceRepository, vehiculeService, employeService, rapport);
    }

    @Test
    void testCheckValidAgence() {
        Agence agence = new Agence();
        agence.setNom("Agence Tunis");
        agence.setVille("Tunis");

        assertTrue(agenceService.check(agence, true));
    }

    @Test
    void testCheckInvalidAgence() {
        Agence agence = new Agence();
        agence.setNom("");
        agence.setVille("Tunis");

        assertFalse(agenceService.check(agence, true));
    }

    @Test
    void testCreateSuccess() {
        Agence agence = new Agence();
        agence.setNom("Agence Sousse");
        agence.setVille("Sousse");

        when(agenceRepository.save(any(Agence.class))).thenAnswer(invocation -> {
            Agence a = invocation.getArgument(0);
            a.setIdAgence(1L);
            return a;
        });

        Agence created = agenceService.create(agence);
        assertNotNull(created);
        assertEquals(1L, created.getIdAgence());
        verify(agenceRepository).save(agence);
    }

    @Test
    void testCreateWithExistingIdThrowsException() {
        Agence agence = new Agence();
        agence.setIdAgence(5L);
        agence.setNom("Agence Sfax");
        agence.setVille("Sfax");

        assertThrows(IllegalArgumentException.class, () -> agenceService.create(agence));
    }

    @Test
    void testFindByIdSuccess() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Agence Test");
        agence.setVille("Tunis");

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));

        Agence found = agenceService.findById(1L);
        assertNotNull(found);
        assertEquals("Agence Test", found.getNom());
    }

    @Test
    void testFindByIdNotFound() {
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> agenceService.findById(99L));
    }

    @Test
    void testFindAll() {
        when(agenceRepository.findAll()).thenReturn(List.of(new Agence(), new Agence()));

        List<Agence> list = agenceService.findAll();
        assertEquals(2, list.size());
    }

    @Test
    void testUpdateSuccess() {
        Agence existing = new Agence();
        existing.setIdAgence(1L);
        existing.setNom("Old Name");
        existing.setVille("Old City");

        Agence updateData = new Agence();
        updateData.setNom("New Name");
        updateData.setVille("New City");
        updateData.setAdresse("New Address");
        updateData.setTelephone("12345678");

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(agenceRepository.save(any(Agence.class))).thenReturn(existing);

        Agence updated = agenceService.update(1L, updateData);
        assertEquals("New Name", updated.getNom());
        assertEquals("New City", updated.getVille());
    }

    @Test
    void testDeleteByIdSuccess() {
        when(agenceRepository.existsById(1L)).thenReturn(true);
        doNothing().when(agenceRepository).deleteById(1L);

        assertDoesNotThrow(() -> agenceService.deleteById(1L));
        verify(agenceRepository).deleteById(1L);
    }

    @Test
    void testDeleteByIdNotFound() {
        when(agenceRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> agenceService.deleteById(99L));
    }

    @Test
    void testHasVehicules() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setVehicules(Set.of(new Vehicule()));

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));

        assertTrue(agenceService.hasVehicules(1L));
    }

    @Test
    void testSimuler() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Agence Centre");
        Vehicule v = new Vehicule();
        agence.setVehicules(Set.of(v));

        when(vehiculeService.calculTarif(v, 5, VehiculeOffre.STANDARD)).thenReturn(500.0);
        when(rapport.generer(agence, 500.0)).thenReturn("Total : 500.0\n");

        String result = agenceService.simuler(agence, 5, VehiculeOffre.STANDARD);
        assertEquals("Total : 500.0\n", result);
    }

    @Test
    void testUpdateAgenceAvecEmployes() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setEffectif(2);

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));
        when(agenceRepository.save(any(Agence.class))).thenReturn(agence);

        Employe emp = new Employe();
        emp.setNom("Ali");

        Agence result = agenceService.updateAgenceAvecEmployes(1L, List.of(emp));
        assertNotNull(result);
        assertEquals(3, result.getEffectif());
        verify(employeService).create(emp);
    }
}
