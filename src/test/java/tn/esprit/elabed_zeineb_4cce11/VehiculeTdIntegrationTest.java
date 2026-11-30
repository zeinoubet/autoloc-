package tn.esprit.elabed_zeineb_4cce11;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.elabed_zeineb_4cce11.domain.Agence;
import tn.esprit.elabed_zeineb_4cce11.domain.CategorieVehicule;
import tn.esprit.elabed_zeineb_4cce11.domain.Client;
import tn.esprit.elabed_zeineb_4cce11.domain.Equipement;
import tn.esprit.elabed_zeineb_4cce11.domain.Maintenance;
import tn.esprit.elabed_zeineb_4cce11.domain.Reservation;
import tn.esprit.elabed_zeineb_4cce11.domain.StatutReservation;
import tn.esprit.elabed_zeineb_4cce11.domain.StatutVehicule;
import tn.esprit.elabed_zeineb_4cce11.domain.Vehicule;
import tn.esprit.elabed_zeineb_4cce11.repository.IAgenceRepository;
import tn.esprit.elabed_zeineb_4cce11.repository.IClientRepository;
import tn.esprit.elabed_zeineb_4cce11.repository.IEquipementRepository;
import tn.esprit.elabed_zeineb_4cce11.repository.IMaintenanceRepository;
import tn.esprit.elabed_zeineb_4cce11.repository.IReservationRepository;
import tn.esprit.elabed_zeineb_4cce11.repository.IVehiculeRepository;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class VehiculeTdIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IEquipementRepository equipementRepository;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IMaintenanceRepository maintenanceRepository;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;
    private Agence agenceTunis;
    private Vehicule vehiculeExistant;
    private Client client;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        agenceTunis = agenceRepository.save(new Agence(null, "Agence Test Lac", "Tunis", "Rue du Lac", "71000000",
                new java.util.ArrayList<>(), new java.util.ArrayList<>()));

        Equipement gps = equipementRepository.save(new Equipement(null, "GPS-TEST", new java.util.HashSet<>()));
        Equipement clim = equipementRepository.save(new Equipement(null, "CLIM-TEST", new java.util.HashSet<>()));

        vehiculeExistant = new Vehicule();
        vehiculeExistant.setImmatriculation("199TU9991");
        vehiculeExistant.setMarque("PeugeotTest");
        vehiculeExistant.setModele("208 GT");
        vehiculeExistant.setCategorie(CategorieVehicule.CITADINE);
        vehiculeExistant.setTarifJournalier(new BigDecimal("85.00"));
        vehiculeExistant.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeExistant.getEquipements().add(gps);
        vehiculeExistant.getEquipements().add(clim);
        agenceTunis.addVehicule(vehiculeExistant);
        vehiculeExistant = vehiculeRepository.save(vehiculeExistant);

        client = clientRepository.save(new Client(null, "Ben Ali", "Sami", "sami.test@example.com", "22111222",
                "PERMIS-TEST-999", LocalDate.now(), new java.util.ArrayList<>()));

        Reservation reservation = new Reservation(null, LocalDate.now().minusDays(2), LocalDate.now().plusDays(2),
                StatutReservation.CONFIRMEE, client, vehiculeExistant, null);
        reservationRepository.save(reservation);
        vehiculeExistant.getReservations().add(reservation);

        Maintenance maintenance = new Maintenance(null, LocalDate.now().minusDays(1), LocalDate.now().plusDays(1),
                "Vidange test", vehiculeExistant);
        maintenanceRepository.save(maintenance);
        vehiculeExistant.getMaintenances().add(maintenance);
    }

    @Test
    void testGetByIdReturnsResponseDtoWithAgenceAndEquipements() throws Exception {
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/vehicules/{id}", vehiculeExistant.getIdVehicule()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(vehiculeExistant.getIdVehicule()))
                .andExpect(jsonPath("$.agenceNom").value("Agence Test Lac"))
                .andExpect(jsonPath("$.equipements", hasSize(2)))
                .andExpect(jsonPath("$.equipements", hasItem("GPS-TEST")));
    }

    @Test
    void testGetAllReturnsResumeDtos() throws Exception {
        mockMvc.perform(get("/vehicules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.immatriculation == '199TU9991')].marque", hasItem("PeugeotTest")));
    }

    @Test
    void testCreateVehiculeValidAndValidationErrors() throws Exception {
        String validJson = """
                {
                  "immatriculation": "120TU1001",
                  "marque": "Renault",
                  "modele": "Clio 5",
                  "categorie": "CITADINE",
                  "tarifJournalier": 95.00,
                  "agenceId": %d
                }
                """.formatted(agenceTunis.getIdAgence());

        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("DISPONIBLE"))
                .andExpect(jsonPath("$.agenceNom").value("Agence Test Lac"));

        // Duplicate immatriculation -> 400
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isBadRequest());

        // Unknown agence -> 404
        String unknownAgenceJson = """
                {
                  "immatriculation": "121TU1002",
                  "marque": "Renault",
                  "modele": "Clio 5",
                  "categorie": "CITADINE",
                  "tarifJournalier": 95.00,
                  "agenceId": 999999
                }
                """;
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(unknownAgenceJson))
                .andExpect(status().isNotFound());

        // Invalid pattern + negative tarif + missing categorie
        String invalidJson = """
                {
                  "immatriculation": "INVALID",
                  "marque": "Renault",
                  "modele": "Clio 5",
                  "categorie": null,
                  "tarifJournalier": -10,
                  "agenceId": null
                }
                """;
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.immatriculation").exists())
                .andExpect(jsonPath("$.categorie").exists())
                .andExpect(jsonPath("$.tarifJournalier").exists())
                .andExpect(jsonPath("$.agenceId").exists());
    }

    @Test
    void testKeywordsAndJoinsEndpoints() throws Exception {
        mockMvc.perform(get("/vehicules/recherche/marque/PeugeotTest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/vehicules/recherche/categorie/CITADINE/statut/DISPONIBLE"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/vehicules/recherche/tarif/50/120"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/vehicules/recherche/modele/gt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.immatriculation == '199TU9991')]", hasSize(1)));

        mockMvc.perform(get("/vehicules/recherche/categories/CITADINE,SUV"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/vehicules/recherche/immatriculation/199TU9991/existe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(true));

        mockMvc.perform(get("/vehicules/recherche/statut/DISPONIBLE/count"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/vehicules/recherche/moins-chers"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/vehicules/recherche/agence/{id}", agenceTunis.getIdAgence()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/vehicules/recherche/sans-agence"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/vehicules/ville/Tunis"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/vehicules/equipement/GPS-TEST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/vehicules/equipements/min/2"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/vehicules/client/{id}", client.getIdClient()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/vehicules/jamais-reserves"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/vehicules/maintenance/" + LocalDate.now()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.immatriculation == '199TU9991')]", hasSize(1)));

        mockMvc.perform(get("/vehicules/stats/par-agence"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.agenceNom == 'Agence Test Lac')].nbVehicules", hasItem(1)));
    }
}
