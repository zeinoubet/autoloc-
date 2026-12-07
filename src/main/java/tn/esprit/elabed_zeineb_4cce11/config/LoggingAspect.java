package tn.esprit.elabed_zeineb_4cce11.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Aspect de journalisation pour la couche service.
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("execution(* tn.esprit.elabed_zeineb_4cce11.service..*.*(..))")
    public void serviceLayerExecution() {
    }

    /**
     * Enregistre le nom de la méthode et les valeurs de ses paramètres avant son exécution.
     */
    @Before("serviceLayerExecution()")
    public void logMethodEntry(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        String args = Arrays.toString(joinPoint.getArgs());
        log.info("Entrée dans la méthode {} avec les paramètres : {}", methodName, args);
    }

    /**
     * Enregistre le nom de la méthode après la fin de son exécution.
     */
    @After("serviceLayerExecution()")
    public void logMethodExit(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        log.info("Fin d'exécution de la méthode {}", methodName);
    }
}
