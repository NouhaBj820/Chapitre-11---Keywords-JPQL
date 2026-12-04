package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipementServiceTest {

    @Mock
    private IEquipementRepository repository;

    private EquipementServiceImpl equipementService;

    @BeforeEach
    void setUp() {
        equipementService = new EquipementServiceImpl(repository);
    }

    private Equipement createSampleEquipement() {
        Equipement eq = new Equipement();
        eq.setLibelle("GPS");
        return eq;
    }

    @Test
    void testCheckValidEquipement() {
        Equipement eq = createSampleEquipement();
        assertTrue(equipementService.check(eq, true));
    }

    @Test
    void testCheckInvalidEquipement() {
        Equipement eq = new Equipement();
        assertFalse(equipementService.check(eq, true));
    }

    @Test
    void testCreateSuccess() {
        Equipement eq = createSampleEquipement();
        when(repository.save(any(Equipement.class))).thenAnswer(invocation -> {
            Equipement arg = invocation.getArgument(0);
            arg.setIdEquipement(1L);
            return arg;
        });

        Equipement created = equipementService.create(eq);
        assertNotNull(created);
        assertEquals(1L, created.getIdEquipement());
    }

    @Test
    void testFindByIdSuccess() {
        Equipement eq = createSampleEquipement();
        eq.setIdEquipement(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(eq));

        Equipement found = equipementService.findById(1L);
        assertNotNull(found);
        assertEquals("GPS", found.getLibelle());
    }

    @Test
    void testFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> equipementService.findById(99L));
    }

    @Test
    void testFindAll() {
        when(repository.findAll()).thenReturn(List.of(createSampleEquipement()));
        List<Equipement> list = equipementService.findAll();
        assertEquals(1, list.size());
    }

    @Test
    void testUpdateSuccess() {
        Equipement existing = createSampleEquipement();
        existing.setIdEquipement(1L);

        Equipement updateData = new Equipement();
        updateData.setLibelle("Siege Bebe");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Equipement.class))).thenReturn(existing);

        Equipement updated = equipementService.update(1L, updateData);
        assertEquals("Siege Bebe", updated.getLibelle());
    }

    @Test
    void testDeleteByIdSuccess() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        assertDoesNotThrow(() -> equipementService.deleteById(1L));
        verify(repository).deleteById(1L);
    }
}
