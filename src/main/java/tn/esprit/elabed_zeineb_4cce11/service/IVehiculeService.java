package tn.esprit.elabed_zeineb_4cce11.service;

import tn.esprit.elabed_zeineb_4cce11.domain.CategorieVehicule;
import tn.esprit.elabed_zeineb_4cce11.domain.StatutVehicule;
import tn.esprit.elabed_zeineb_4cce11.web.dto.NbVehiculesAgenceDTO;
import tn.esprit.elabed_zeineb_4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.elabed_zeineb_4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.elabed_zeineb_4cce11.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResumeDTO> findAll();

    VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto);

    void deleteById(Long id);

    // K1 - K10
    List<VehiculeResumeDTO> findByMarque(String marque);

    List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    List<VehiculeResumeDTO> findByTarifBetween(BigDecimal min, BigDecimal max);

    List<VehiculeResumeDTO> findByModeleContenant(String motCle);

    List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories);

    boolean existsByImmatriculation(String immatriculation);

    long countByStatut(StatutVehicule statut);

    List<VehiculeResumeDTO> findTop3MoinsChers();

    List<VehiculeResumeDTO> findByAgenceId(Long agenceId);

    List<VehiculeResumeDTO> findSansAgence();

    // J1 - J8
    List<VehiculeResumeDTO> findByVilleAgence(String ville);

    List<VehiculeResumeDTO> findByEquipement(String libelle);

    List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n);

    List<VehiculeResumeDTO> findReservesParClient(Long clientId);

    List<VehiculeResumeDTO> findJamaisReserves();

    List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date);

    List<NbVehiculesAgenceDTO> compterParAgence();
}
