package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;
    @Mock
    EntrepriseRepository entrepriseRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    @Test
    void addEquipe_enregistreEquipe() {
        Equipe equipe = Equipe.builder().nom("DevOps").build();
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertSame(equipe, equipeService.addEquipe(equipe));
        verify(equipeRepository).save(equipe);
    }

    @Test
    void updateEquipe_enregistreEquipe() {
        Equipe equipe = Equipe.builder().id(1L).nom("Cloud").build();
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertSame(equipe, equipeService.updateEquipe(equipe));
    }

    @Test
    void deleteEquipe_supprimeParId() {
        equipeService.deleteEquipe(1L);

        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipeById_retourneEquipe() {
        Equipe equipe = Equipe.builder().id(1L).build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));

        assertSame(equipe, equipeService.getEquipeById(1L));
    }

    @Test
    void getEquipeById_retourneNullSiAbsente() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(equipeService.getEquipeById(99L));
    }

    @Test
    void getAllEquipes_retourneToutes() {
        when(equipeRepository.findAll()).thenReturn(List.of(new Equipe(), new Equipe()));

        assertEquals(2, equipeService.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise_filtreParEntreprise() {
        when(equipeRepository.findByEntrepriseId(5L)).thenReturn(List.of(new Equipe()));

        assertEquals(1, equipeService.getEquipesByEntreprise(5L).size());
    }

    @Test
    void assignEquipeToEntreprise_lieEntreprise() {
        Equipe equipe = Equipe.builder().id(1L).build();
        Entreprise entreprise = Entreprise.builder().id(5L).nom("ESPRIT").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(5L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe resultat = equipeService.assignEquipeToEntreprise(1L, 5L);

        assertSame(entreprise, resultat.getEntreprise());
    }

    @Test
    void assignEquipeToProjet_ajouteProjet() {
        Equipe equipe = Equipe.builder().id(1L).build();
        Projet projet = Projet.builder().id(7L).sujet("CI/CD").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(7L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe resultat = equipeService.assignEquipeToProjet(1L, 7L);

        assertTrue(resultat.getProjets().contains(projet));
    }
}
