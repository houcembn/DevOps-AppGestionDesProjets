package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl entrepriseService;

    @Test
    void addEntreprise_enregistreEntreprise() {
        Entreprise entreprise = Entreprise.builder().nom("ESPRIT").adresse("Tunis").build();
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        assertSame(entreprise, entrepriseService.addEntreprise(entreprise));
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void updateEntreprise_enregistreEntreprise() {
        Entreprise entreprise = Entreprise.builder().id(1L).nom("ESPRIT").adresse("Ariana").build();
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        Entreprise resultat = entrepriseService.updateEntreprise(entreprise);

        assertSame(entreprise, resultat);
        assertEquals("Ariana", resultat.getAdresse());
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void deleteEntreprise_supprimeParId() {
        entrepriseService.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_retourneEntreprise() {
        Entreprise entreprise = Entreprise.builder().id(1L).nom("ESPRIT").build();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));

        assertSame(entreprise, entrepriseService.getEntrepriseById(1L));
    }

    @Test
    void getEntrepriseById_retourneNullSiAbsente() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(entrepriseService.getEntrepriseById(99L));
    }

    @Test
    void getAllEntreprises_retourneToutes() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(new Entreprise(), new Entreprise()));

        assertEquals(2, entrepriseService.getAllEntreprises().size());
        verify(entrepriseRepository).findAll();
    }

    @Test
    void getAllEntreprises_retourneListeVide() {
        when(entrepriseRepository.findAll()).thenReturn(List.of());

        assertTrue(entrepriseService.getAllEntreprises().isEmpty());
    }
}
