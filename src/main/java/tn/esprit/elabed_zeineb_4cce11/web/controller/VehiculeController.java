package tn.esprit.elabed_zeineb_4cce11.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.elabed_zeineb_4cce11.domain.CategorieVehicule;
import tn.esprit.elabed_zeineb_4cce11.domain.StatutVehicule;
import tn.esprit.elabed_zeineb_4cce11.service.IVehiculeService;
import tn.esprit.elabed_zeineb_4cce11.web.dto.NbVehiculesAgenceDTO;
import tn.esprit.elabed_zeineb_4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.elabed_zeineb_4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.elabed_zeineb_4cce11.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicules", description = "Gestion du parc de véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    @Operation(summary = "Lister tous les véhicules (format résumé)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules récupérée avec succès")
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un véhicule détaillé par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    public VehiculeResponseDTO findById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou immatriculation déjà utilisée"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")
    })
    public ResponseEntity<VehiculeResponseDTO> create(@Valid @RequestBody VehiculeRequestDTO dto) {
        VehiculeResponseDTO created = vehiculeService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un véhicule existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule mis à jour avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides pour la modification"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou agence introuvable")
    })
    public VehiculeResponseDTO update(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id,
                                      @Valid @RequestBody VehiculeRequestDTO dto) {
        return vehiculeService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un véhicule par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    public void deleteById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    // --- Endpoints Keywords (K1 - K10) ---

    @GetMapping("/recherche/marque/{marque}")
    @Operation(summary = "K1 : Rechercher les véhicules d'une marque")
    public List<VehiculeResumeDTO> findByMarque(@PathVariable String marque) {
        return vehiculeService.findByMarque(marque);
    }

    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")
    @Operation(summary = "K2 : Rechercher les véhicules par catégorie et statut")
    public List<VehiculeResumeDTO> findByCategorieAndStatut(@PathVariable CategorieVehicule categorie,
                                                            @PathVariable StatutVehicule statut) {
        return vehiculeService.findByCategorieAndStatut(categorie, statut);
    }

    @GetMapping("/recherche/tarif/{min}/{max}")
    @Operation(summary = "K3 : Rechercher les véhicules dont le tarif est entre min et max, triés par tarif croissant")
    public List<VehiculeResumeDTO> findByTarifBetween(@PathVariable BigDecimal min,
                                                      @PathVariable BigDecimal max) {
        return vehiculeService.findByTarifBetween(min, max);
    }

    @GetMapping("/recherche/modele/{motCle}")
    @Operation(summary = "K4 : Rechercher les véhicules dont le modèle contient un mot-clé (insensible à la casse)")
    public List<VehiculeResumeDTO> findByModeleContenant(@PathVariable String motCle) {
        return vehiculeService.findByModeleContenant(motCle);
    }

    @GetMapping("/recherche/categories/{categories}")
    @Operation(summary = "K5 : Rechercher les véhicules appartenant à une liste de catégories")
    public List<VehiculeResumeDTO> findByCategories(@PathVariable List<CategorieVehicule> categories) {
        return vehiculeService.findByCategories(categories);
    }

    @GetMapping("/recherche/immatriculation/{immatriculation}/existe")
    @Operation(summary = "K6 : Vérifier si une immatriculation existe déjà")
    public boolean existsByImmatriculation(@PathVariable String immatriculation) {
        return vehiculeService.existsByImmatriculation(immatriculation);
    }

    @GetMapping("/recherche/statut/{statut}/count")
    @Operation(summary = "K7 : Compter le nombre de véhicules dans un statut")
    public long countByStatut(@PathVariable StatutVehicule statut) {
        return vehiculeService.countByStatut(statut);
    }

    @GetMapping("/recherche/moins-chers")
    @Operation(summary = "K8 : Lister les 3 véhicules les moins chers")
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return vehiculeService.findTop3MoinsChers();
    }

    @GetMapping("/recherche/agence/{agenceId}")
    @Operation(summary = "K9 : Lister les véhicules d'une agence par son identifiant")
    public List<VehiculeResumeDTO> findByAgenceId(@PathVariable Long agenceId) {
        return vehiculeService.findByAgenceId(agenceId);
    }

    @GetMapping("/recherche/sans-agence")
    @Operation(summary = "K10 : Lister les véhicules sans agence")
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeService.findSansAgence();
    }

    // --- Endpoints Jointures JPQL (J1 - J8) ---

    @GetMapping("/ville/{ville}")
    @Operation(summary = "J1 : Lister les véhicules des agences d'une ville")
    public List<VehiculeResumeDTO> findByVilleAgence(@PathVariable String ville) {
        return vehiculeService.findByVilleAgence(ville);
    }

    @GetMapping("/equipement/{libelle}")
    @Operation(summary = "J2 : Lister les véhicules possédant un équipement donné")
    public List<VehiculeResumeDTO> findByEquipement(@PathVariable String libelle) {
        return vehiculeService.findByEquipement(libelle);
    }

    @GetMapping("/equipements/min/{n}")
    @Operation(summary = "J3 : Lister les véhicules possédant au moins N équipements")
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(@PathVariable long n) {
        return vehiculeService.findAvecAuMoinsNEquipements(n);
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "J4 : Lister les véhicules déjà réservés par un client")
    public List<VehiculeResumeDTO> findReservesParClient(@PathVariable Long clientId) {
        return vehiculeService.findReservesParClient(clientId);
    }

    @GetMapping("/jamais-reserves")
    @Operation(summary = "J5 : Lister les véhicules jamais réservés")
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return vehiculeService.findJamaisReserves();
    }

    @GetMapping("/maintenance/{date}")
    @Operation(summary = "J6 : Lister les véhicules en maintenance à une date donnée (YYYY-MM-DD)")
    public List<VehiculeResumeDTO> findEnMaintenanceLe(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return vehiculeService.findEnMaintenanceLe(date);
    }

    @GetMapping("/stats/par-agence")
    @Operation(summary = "J8 : Compter le nombre de véhicules par agence")
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return vehiculeService.compterParAgence();
    }
}
