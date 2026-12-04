package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeServiceTest {

    @Mock
    private IEmployeRepository repository;

    private EmployeServiceImpl employeService;

    @BeforeEach
    void setUp() {
        employeService = new EmployeServiceImpl(repository);
    }

    private Employe createSampleEmploye() {
        Employe e = new Employe();
        e.setNom("Gharbi");
        e.setPrenom("Mouna");
        e.setRole(RoleEmploye.AGENT);
        return e;
    }

    @Test
    void testCheckValidEmploye() {
        Employe e = createSampleEmploye();
        assertTrue(employeService.check(e, true));
    }

    @Test
    void testCheckInvalidEmploye() {
        Employe e = new Employe();
        assertFalse(employeService.check(e, true));
    }

    @Test
    void testCreateSuccess() {
        Employe e = createSampleEmploye();
        when(repository.save(any(Employe.class))).thenAnswer(invocation -> {
            Employe arg = invocation.getArgument(0);
            arg.setIdEmploye(1L);
            return arg;
        });

        Employe created = employeService.create(e);
        assertNotNull(created);
        assertEquals(1L, created.getIdEmploye());
    }

    @Test
    void testFindByIdSuccess() {
        Employe e = createSampleEmploye();
        e.setIdEmploye(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(e));

        Employe found = employeService.findById(1L);
        assertNotNull(found);
        assertEquals("Gharbi", found.getNom());
    }

    @Test
    void testFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> employeService.findById(99L));
    }

    @Test
    void testFindAll() {
        when(repository.findAll()).thenReturn(List.of(createSampleEmploye()));
        List<Employe> list = employeService.findAll();
        assertEquals(1, list.size());
    }

    @Test
    void testUpdateSuccess() {
        Employe existing = createSampleEmploye();
        existing.setIdEmploye(1L);

        Employe updateData = new Employe();
        updateData.setNom("Ben Salah");
        updateData.setPrenom("Karim");
        updateData.setRole(RoleEmploye.MANAGER);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Employe.class))).thenReturn(existing);

        Employe updated = employeService.update(1L, updateData);
        assertEquals("Ben Salah", updated.getNom());
        assertEquals(RoleEmploye.MANAGER, updated.getRole());
    }

    @Test
    void testDeleteByIdSuccess() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        assertDoesNotThrow(() -> employeService.deleteById(1L));
        verify(repository).deleteById(1L);
    }
}
