package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContratServiceTest {

    @Mock
    private IContratRepository repository;

    private ContratServiceImpl contratService;

    @BeforeEach
    void setUp() {
        contratService = new ContratServiceImpl(repository);
    }

    private Contrat createSampleContrat() {
        Contrat c = new Contrat();
        c.setDateSignature(LocalDate.now());
        c.setMontantTotal(new BigDecimal("500.00"));
        c.setValide(true);
        return c;
    }

    @Test
    void testCheckValidContrat() {
        Contrat c = createSampleContrat();
        assertTrue(contratService.check(c, true));
    }

    @Test
    void testCheckInvalidContrat() {
        Contrat c = new Contrat();
        assertFalse(contratService.check(c, true));
    }

    @Test
    void testCreateSuccess() {
        Contrat c = createSampleContrat();
        when(repository.save(any(Contrat.class))).thenAnswer(invocation -> {
            Contrat arg = invocation.getArgument(0);
            arg.setIdContrat(1L);
            return arg;
        });

        Contrat created = contratService.create(c);
        assertNotNull(created);
        assertEquals(1L, created.getIdContrat());
    }

    @Test
    void testFindByIdSuccess() {
        Contrat c = createSampleContrat();
        c.setIdContrat(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(c));

        Contrat found = contratService.findById(1L);
        assertNotNull(found);
        assertTrue(found.isValide());
    }

    @Test
    void testFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> contratService.findById(99L));
    }

    @Test
    void testFindAll() {
        when(repository.findAll()).thenReturn(List.of(createSampleContrat()));
        List<Contrat> contrats = contratService.findAll();
        assertEquals(1, contrats.size());
    }

    @Test
    void testUpdateSuccess() {
        Contrat existing = createSampleContrat();
        existing.setIdContrat(1L);

        Contrat updateData = new Contrat();
        updateData.setDateSignature(LocalDate.now());
        updateData.setMontantTotal(new BigDecimal("700.00"));
        updateData.setValide(false);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Contrat.class))).thenReturn(existing);

        Contrat updated = contratService.update(1L, updateData);
        assertEquals(new BigDecimal("700.00"), updated.getMontantTotal());
        assertFalse(updated.isValide());
    }

    @Test
    void testDeleteByIdSuccess() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        assertDoesNotThrow(() -> contratService.deleteById(1L));
        verify(repository).deleteById(1L);
    }
}
