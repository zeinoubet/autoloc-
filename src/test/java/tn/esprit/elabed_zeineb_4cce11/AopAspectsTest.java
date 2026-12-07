package tn.esprit.elabed_zeineb_4cce11;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import tn.esprit.elabed_zeineb_4cce11.config.ExceptionHandlingAspect;
import tn.esprit.elabed_zeineb_4cce11.config.LoggingAspect;
import tn.esprit.elabed_zeineb_4cce11.config.PerformanceAspect;
import tn.esprit.elabed_zeineb_4cce11.domain.CategorieVehicule;
import tn.esprit.elabed_zeineb_4cce11.domain.StatutVehicule;
import tn.esprit.elabed_zeineb_4cce11.domain.Vehicule;
import tn.esprit.elabed_zeineb_4cce11.exception.ResourceNotFoundException;
import tn.esprit.elabed_zeineb_4cce11.repository.IAgenceRepository;
import tn.esprit.elabed_zeineb_4cce11.repository.IVehiculeRepository;
import tn.esprit.elabed_zeineb_4cce11.service.IVehiculeService;
import tn.esprit.elabed_zeineb_4cce11.service.VehiculeServiceImpl;
import tn.esprit.elabed_zeineb_4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.elabed_zeineb_4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.elabed_zeineb_4cce11.web.dto.VehiculeResumeDTO;
import tn.esprit.elabed_zeineb_4cce11.web.mapper.VehiculeMapper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AopAspectsTest {

    private AnnotationConfigApplicationContext context;
    private ListAppender<ILoggingEvent> listAppender;
    private IVehiculeService vehiculeService;
    private AtomicBoolean simulateSlowCall;

    @Configuration
    @EnableAspectJAutoProxy
    @Import({LoggingAspect.class, PerformanceAspect.class, ExceptionHandlingAspect.class})
    static class AopTestConfig {

        @Bean
        AtomicBoolean simulateSlowCall() {
            return new AtomicBoolean(false);
        }

        @SuppressWarnings("unchecked")
        private static <T> T createStubProxy(Class<T> iface, InvocationHandler delegate) {
            return (T) Proxy.newProxyInstance(
                    iface.getClassLoader(),
                    new Class<?>[]{iface},
                    (proxy, method, args) -> {
                        if (method.getDeclaringClass() == Object.class) {
                            return switch (method.getName()) {
                                case "hashCode" -> System.identityHashCode(proxy);
                                case "equals" -> proxy == args[0];
                                case "toString" -> iface.getSimpleName() + "Stub";
                                default -> null;
                            };
                        }
                        return delegate.invoke(proxy, method, args);
                    }
            );
        }

        @Bean
        IVehiculeRepository vehiculeRepository(AtomicBoolean simulateSlowCall) {
            return createStubProxy(IVehiculeRepository.class, (proxy, method, args) -> {
                if ("findByIdAvecEquipements".equals(method.getName())) {
                    Long id = (Long) args[0];
                    if (Long.valueOf(42L).equals(id)) {
                        Vehicule vehicule = new Vehicule();
                        vehicule.setIdVehicule(42L);
                        vehicule.setImmatriculation("120TU1001");
                        vehicule.setMarque("Renault");
                        vehicule.setModele("Clio 5");
                        vehicule.setCategorie(CategorieVehicule.CITADINE);
                        vehicule.setTarifJournalier(new BigDecimal("95.00"));
                        vehicule.setStatut(StatutVehicule.DISPONIBLE);
                        return Optional.of(vehicule);
                    }
                    return Optional.empty();
                }
                if ("findAll".equals(method.getName())) {
                    if (simulateSlowCall.get()) {
                        Thread.sleep(1050L);
                    }
                    return List.of();
                }
                throw new UnsupportedOperationException("Méthode non mockée : " + method.getName());
            });
        }

        @Bean
        IAgenceRepository agenceRepository() {
            return createStubProxy(IAgenceRepository.class, (proxy, method, args) -> {
                throw new UnsupportedOperationException("Méthode non mockée : " + method.getName());
            });
        }

        @Bean
        VehiculeMapper vehiculeMapper() {
            return new VehiculeMapper() {
                @Override
                public VehiculeResponseDTO toDto(Vehicule vehicule) {
                    return new VehiculeResponseDTO(
                            vehicule.getIdVehicule(),
                            vehicule.getImmatriculation(),
                            vehicule.getMarque(),
                            vehicule.getModele(),
                            vehicule.getCategorie(),
                            vehicule.getTarifJournalier(),
                            vehicule.getStatut(),
                            "Agence Test",
                            List.of()
                    );
                }

                @Override
                public VehiculeResumeDTO toResumeDto(Vehicule vehicule) {
                    return null;
                }

                @Override
                public List<VehiculeResumeDTO> toResumeDtoList(List<Vehicule> vehicules) {
                    return List.of();
                }

                @Override
                public Vehicule toEntity(VehiculeRequestDTO dto) {
                    return null;
                }
            };
        }

        @Bean
        IVehiculeService vehiculeService(
                IVehiculeRepository vehiculeRepository,
                IAgenceRepository agenceRepository,
                VehiculeMapper vehiculeMapper) {
            return new VehiculeServiceImpl(vehiculeRepository, agenceRepository, vehiculeMapper);
        }
    }

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext(AopTestConfig.class);
        vehiculeService = context.getBean(IVehiculeService.class);
        simulateSlowCall = context.getBean(AtomicBoolean.class);
        simulateSlowCall.set(false);

        listAppender = new ListAppender<>();
        listAppender.start();
        attachAppender(LoggingAspect.class);
        attachAppender(PerformanceAspect.class);
        attachAppender(ExceptionHandlingAspect.class);
    }

    @AfterEach
    void tearDown() {
        detachAppender(LoggingAspect.class);
        detachAppender(PerformanceAspect.class);
        detachAppender(ExceptionHandlingAspect.class);
        if (context != null) {
            context.close();
        }
    }

    private void attachAppender(Class<?> aspectClass) {
        Logger logger = (Logger) LoggerFactory.getLogger(aspectClass);
        logger.addAppender(listAppender);
    }

    private void detachAppender(Class<?> aspectClass) {
        Logger logger = (Logger) LoggerFactory.getLogger(aspectClass);
        logger.detachAppender(listAppender);
    }

    @Test
    void mainApplicationClassHasEnableAspectJAutoProxy() {
        assertThat(ElabedZeineb4Cce11Application.class.isAnnotationPresent(EnableAspectJAutoProxy.class))
                .isTrue();
    }

    @Test
    void loggingAndPerformanceAspectsLogMethodCallParametersAndDuration() {
        VehiculeResponseDTO result = vehiculeService.findById(42L);

        assertThat(result.id()).isEqualTo(42L);
        assertThat(result.immatriculation()).isEqualTo("120TU1001");

        List<String> messages = listAppender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .toList();

        assertThat(messages).anyMatch(msg -> msg.contains("findById") && msg.contains("42"));
        assertThat(messages).anyMatch(msg -> msg.contains("Fin d'exécution") && msg.contains("findById"));
        assertThat(messages).anyMatch(msg -> msg.contains("Temps d'exécution") && msg.contains("findById") && msg.contains("ms"));
        assertThat(listAppender.list).noneMatch(event -> event.getLevel() == Level.WARN);
        assertThat(listAppender.list).noneMatch(event -> event.getLevel() == Level.ERROR);
    }

    @Test
    void performanceAspectWarnsWhenExecutionExceeds1000Ms() {
        simulateSlowCall.set(true);

        vehiculeService.findAll();

        assertThat(listAppender.list)
                .anyMatch(event -> event.getLevel() == Level.WARN
                        && event.getFormattedMessage().contains("findAll")
                        && event.getFormattedMessage().contains("1000 ms"));
    }

    @Test
    void exceptionHandlingAspectLogsErrorWhenServiceThrows() {
        assertThatThrownBy(() -> vehiculeService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);

        assertThat(listAppender.list)
                .anyMatch(event -> event.getLevel() == Level.ERROR
                        && event.getFormattedMessage().contains("findById")
                        && event.getFormattedMessage().contains("ResourceNotFoundException"));
    }
}
