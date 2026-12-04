package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private IReservationRepository repository;

    private ReservationServiceImpl reservationService;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationServiceImpl(repository);
    }

    private Reservation createSampleReservation() {
        Reservation r = new Reservation();
        r.setDateDebut(LocalDate.now());
        r.setDateFin(LocalDate.now().plusDays(3));
        r.setStatut(StatutReservation.CONFIRMEE);
        return r;
    }

    @Test
    void testCheckValidReservation() {
        Reservation r = createSampleReservation();
        assertTrue(reservationService.check(r, true));
    }

    @Test
    void testCheckInvalidReservation() {
        Reservation r = new Reservation();
        assertFalse(reservationService.check(r, true));
    }

    @Test
    void testCreateSuccess() {
        Reservation r = createSampleReservation();
        when(repository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation arg = invocation.getArgument(0);
            arg.setIdReservation(1L);
            return arg;
        });

        Reservation created = reservationService.create(r);
        assertNotNull(created);
        assertEquals(1L, created.getIdReservation());
    }

    @Test
    void testFindByIdSuccess() {
        Reservation r = createSampleReservation();
        r.setIdReservation(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(r));

        Reservation found = reservationService.findById(1L);
        assertNotNull(found);
        assertEquals(StatutReservation.CONFIRMEE, found.getStatut());
    }

    @Test
    void testFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> reservationService.findById(99L));
    }

    @Test
    void testFindAll() {
        when(repository.findAll()).thenReturn(List.of(createSampleReservation()));
        List<Reservation> list = reservationService.findAll();
        assertEquals(1, list.size());
    }

    @Test
    void testUpdateSuccess() {
        Reservation existing = createSampleReservation();
        existing.setIdReservation(1L);

        Reservation updateData = new Reservation();
        updateData.setDateDebut(LocalDate.now());
        updateData.setDateFin(LocalDate.now().plusDays(7));
        updateData.setStatut(StatutReservation.TERMINEE);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Reservation.class))).thenReturn(existing);

        Reservation updated = reservationService.update(1L, updateData);
        assertEquals(StatutReservation.TERMINEE, updated.getStatut());
    }

    @Test
    void testDeleteByIdSuccess() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        assertDoesNotThrow(() -> reservationService.deleteById(1L));
        verify(repository).deleteById(1L);
    }
}
