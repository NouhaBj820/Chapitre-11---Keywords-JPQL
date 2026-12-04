package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private IClientRepository repository;

    private ClientServiceImpl clientService;

    @BeforeEach
    void setUp() {
        clientService = new ClientServiceImpl(repository);
    }

    private Client createSampleClient() {
        Client c = new Client();
        c.setNom("Trabelsi");
        c.setPrenom("Mohamed");
        c.setEmail("mohamed.trabelsi@example.com");
        return c;
    }

    @Test
    void testCheckValidClient() {
        Client c = createSampleClient();
        assertTrue(clientService.check(c, true));
    }

    @Test
    void testCheckInvalidClient() {
        Client c = new Client();
        assertFalse(clientService.check(c, true));
    }

    @Test
    void testCreateSuccess() {
        Client c = createSampleClient();
        when(repository.save(any(Client.class))).thenAnswer(invocation -> {
            Client arg = invocation.getArgument(0);
            arg.setIdClient(1L);
            return arg;
        });

        Client created = clientService.create(c);
        assertNotNull(created);
        assertEquals(1L, created.getIdClient());
    }

    @Test
    void testFindByIdSuccess() {
        Client c = createSampleClient();
        c.setIdClient(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(c));

        Client found = clientService.findById(1L);
        assertNotNull(found);
        assertEquals("Trabelsi", found.getNom());
    }

    @Test
    void testFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> clientService.findById(99L));
    }

    @Test
    void testFindAll() {
        when(repository.findAll()).thenReturn(List.of(createSampleClient()));
        List<Client> clients = clientService.findAll();
        assertEquals(1, clients.size());
    }

    @Test
    void testUpdateSuccess() {
        Client existing = createSampleClient();
        existing.setIdClient(1L);

        Client updateData = new Client();
        updateData.setNom("NouveauNom");
        updateData.setPrenom("NouveauPrenom");
        updateData.setEmail("nouveau@example.com");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Client.class))).thenReturn(existing);

        Client updated = clientService.update(1L, updateData);
        assertEquals("NouveauNom", updated.getNom());
    }

    @Test
    void testDeleteByIdSuccess() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        assertDoesNotThrow(() -> clientService.deleteById(1L));
        verify(repository).deleteById(1L);
    }
}
