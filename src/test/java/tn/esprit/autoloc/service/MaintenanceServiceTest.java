package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceTest {

    @Mock
    private IMaintenanceRepository repository;

    private MaintenanceServiceImpl maintenanceService;

    @BeforeEach
    void setUp() {
        maintenanceService = new MaintenanceServiceImpl(repository);
    }

    private Maintenance createSampleMaintenance() {
        Maintenance m = new Maintenance();
        m.setDateDebut(LocalDate.now());
        m.setDescription("Vidange");
        return m;
    }

    @Test
    void testCheckValidMaintenance() {
        Maintenance m = createSampleMaintenance();
        assertTrue(maintenanceService.check(m, true));
    }

    @Test
    void testCheckInvalidMaintenance() {
        Maintenance m = new Maintenance();
        assertFalse(maintenanceService.check(m, true));
    }

    @Test
    void testCreateSuccess() {
        Maintenance m = createSampleMaintenance();
        when(repository.save(any(Maintenance.class))).thenAnswer(invocation -> {
            Maintenance arg = invocation.getArgument(0);
            arg.setIdMaintenance(1L);
            return arg;
        });

        Maintenance created = maintenanceService.create(m);
        assertNotNull(created);
        assertEquals(1L, created.getIdMaintenance());
    }

    @Test
    void testFindByIdSuccess() {
        Maintenance m = createSampleMaintenance();
        m.setIdMaintenance(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(m));

        Maintenance found = maintenanceService.findById(1L);
        assertNotNull(found);
        assertEquals("Vidange", found.getDescription());
    }

    @Test
    void testFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> maintenanceService.findById(99L));
    }

    @Test
    void testFindAll() {
        when(repository.findAll()).thenReturn(List.of(createSampleMaintenance()));
        List<Maintenance> list = maintenanceService.findAll();
        assertEquals(1, list.size());
    }

    @Test
    void testUpdateSuccess() {
        Maintenance existing = createSampleMaintenance();
        existing.setIdMaintenance(1L);

        Maintenance updateData = new Maintenance();
        updateData.setDateDebut(LocalDate.now());
        updateData.setDescription("Changement plaquettes");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Maintenance.class))).thenReturn(existing);

        Maintenance updated = maintenanceService.update(1L, updateData);
        assertEquals("Changement plaquettes", updated.getDescription());
    }

    @Test
    void testDeleteByIdSuccess() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        assertDoesNotThrow(() -> maintenanceService.deleteById(1L));
        verify(repository).deleteById(1L);
    }
}
