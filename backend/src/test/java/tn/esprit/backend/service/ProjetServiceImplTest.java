package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    @Test
    void addProjet_enregistreProjet() {
        Projet projet = Projet.builder().sujet("CI/CD").build();
        when(projetRepository.save(projet)).thenReturn(projet);

        assertSame(projet, projetService.addProjet(projet));
        verify(projetRepository).save(projet);
    }

    @Test
    void updateProjet_enregistreProjet() {
        Projet projet = Projet.builder().id(1L).sujet("Kubernetes").build();
        when(projetRepository.save(projet)).thenReturn(projet);

        Projet resultat = projetService.updateProjet(projet);

        assertSame(projet, resultat);
        assertEquals("Kubernetes", resultat.getSujet());
        verify(projetRepository).save(projet);
    }

    @Test
    void deleteProjet_supprimeParId() {
        projetService.deleteProjet(1L);

        verify(projetRepository).deleteById(1L);
    }

    @Test
    void getProjetById_retourneProjet() {
        Projet projet = Projet.builder().id(1L).sujet("CI/CD").build();
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));

        assertSame(projet, projetService.getProjetById(1L));
    }

    @Test
    void getProjetById_retourneNullSiAbsent() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(projetService.getProjetById(99L));
    }

    @Test
    void getAllProjets_retourneTous() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet(), new Projet(), new Projet()));

        assertEquals(3, projetService.getAllProjets().size());
        verify(projetRepository).findAll();
    }

    @Test
    void getAllProjets_retourneListeVide() {
        when(projetRepository.findAll()).thenReturn(List.of());

        assertTrue(projetService.getAllProjets().isEmpty());
    }
}
