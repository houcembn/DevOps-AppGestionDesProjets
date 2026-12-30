package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl projetDetailleService;

    @Test
    void addProjetDetaille_enregistreProjetDetaille() {
        ProjetDetaille detail = ProjetDetaille.builder()
                .description("Pipeline Jenkins")
                .technologie("Spring Boot")
                .coutProvisoire(1500.0)
                .dateDebut(LocalDate.of(2026, 1, 15))
                .build();
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        assertSame(detail, projetDetailleService.addProjetDetaille(detail));
        verify(projetDetailleRepository).save(detail);
    }

    @Test
    void updateProjetDetaille_enregistreProjetDetaille() {
        ProjetDetaille detail = ProjetDetaille.builder().id(1L).coutProvisoire(2000.0).build();
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        ProjetDetaille resultat = projetDetailleService.updateProjetDetaille(detail);

        assertSame(detail, resultat);
        assertEquals(2000.0, resultat.getCoutProvisoire());
    }

    @Test
    void deleteProjetDetaille_supprimeParId() {
        projetDetailleService.deleteProjetDetaille(1L);

        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getProjetDetailleById_retourneProjetDetaille() {
        ProjetDetaille detail = ProjetDetaille.builder().id(1L).build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));

        assertSame(detail, projetDetailleService.getProjetDetailleById(1L));
    }

    @Test
    void getProjetDetailleById_retourneNullSiAbsent() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(projetDetailleService.getProjetDetailleById(99L));
    }

    @Test
    void getAllProjetsDetailles_retourneTous() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(new ProjetDetaille(), new ProjetDetaille()));

        assertEquals(2, projetDetailleService.getAllProjetsDetailles().size());
    }

    @Test
    void getProjetDetaillesByProjet_filtreParProjet() {
        when(projetDetailleRepository.findByProjetId(7L)).thenReturn(List.of(new ProjetDetaille()));

        assertEquals(1, projetDetailleService.getProjetDetaillesByProjet(7L).size());
        verify(projetDetailleRepository).findByProjetId(7L);
    }

    @Test
    void assignProjetDetailleToProjet_lieProjet() {
        ProjetDetaille detail = ProjetDetaille.builder().id(1L).build();
        Projet projet = Projet.builder().id(7L).sujet("CI/CD").build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(7L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        ProjetDetaille resultat = projetDetailleService.assignProjetDetailleToProjet(1L, 7L);

        assertSame(projet, resultat.getProjet());
        verify(projetDetailleRepository).save(detail);
    }

    @Test
    void assignProjetDetailleToProjet_projetIntrouvable_projetNull() {
        ProjetDetaille detail = ProjetDetaille.builder().id(1L).build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        assertNull(projetDetailleService.assignProjetDetailleToProjet(1L, 99L).getProjet());
    }

    @Test
    void assignProjetDetailleToProjet_detailIntrouvable_leveException() {
        // Comportement actuel du service : findById(...).orElse(null) puis setProjet -> NullPointerException
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());
        when(projetRepository.findById(7L)).thenReturn(Optional.of(new Projet()));

        assertThrows(NullPointerException.class,
                () -> projetDetailleService.assignProjetDetailleToProjet(99L, 7L));
        verify(projetDetailleRepository, never()).save(any());
    }
}
