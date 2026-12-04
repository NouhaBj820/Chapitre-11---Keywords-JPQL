package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaiementServiceTest {

    @Mock
    private IPaiementRepository repository;

    private PaiementServiceImpl paiementService;

    @BeforeEach
    void setUp() {
        paiementService = new PaiementServiceImpl(repository);
    }

    private Paiement createSamplePaiement() {
        Paiement p = new Paiement();
        p.setIdPaiement(1L);
        p.setMontant(new BigDecimal("250.00"));
        p.setDatePaiement(LocalDate.now());
        p.setModePaiement(ModePaiement.CARTE);
        return p;
    }

    @Test
    void testFindByIdSuccess() {
        Paiement p = createSamplePaiement();
        when(repository.findById(1L)).thenReturn(Optional.of(p));

        Paiement found = paiementService.findById(1L);
        assertNotNull(found);
        assertEquals(new BigDecimal("250.00"), found.getMontant());
    }

    @Test
    void testFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> paiementService.findById(99L));
    }

    @Test
    void testFindAll() {
        when(repository.findAll()).thenReturn(List.of(createSamplePaiement()));
        List<Paiement> list = paiementService.findAll();
        assertEquals(1, list.size());
    }

    @Test
    void testCreateThrowsUnsupportedOperationException() {
        Paiement p = createSamplePaiement();
        assertThrows(UnsupportedOperationException.class, () -> paiementService.create(p));
    }

    @Test
    void testUpdateThrowsUnsupportedOperationException() {
        Paiement p = createSamplePaiement();
        assertThrows(UnsupportedOperationException.class, () -> paiementService.update(1L, p));
    }

    @Test
    void testDeleteThrowsUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> paiementService.deleteById(1L));
    }

    @Test
    void testCheckReturnsFalse() {
        Paiement p = createSamplePaiement();
        assertFalse(paiementService.check(p, true));
    }
}
