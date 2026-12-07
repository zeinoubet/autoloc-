package tn.esprit.elabed_zeineb_4cce11.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Aspect de gestion centralisée des exceptions pour la couche service.
 */
@Aspect
@Component
@Slf4j
public class ExceptionHandlingAspect {

    /**
     * Intercepte toute exception levée par une méthode du package service
     * et journalise un message d'erreur détaillé.
     */
    @AfterThrowing(
            pointcut = "execution(* tn.esprit.elabed_zeineb_4cce11.service..*.*(..))",
            throwing = "exception"
    )
    public void logServiceException(JoinPoint joinPoint, Throwable exception) {
        String methodName = joinPoint.getSignature().toShortString();
        log.error("Exception déclenchée dans {} : [{}] - {}",
                methodName, exception.getClass().getSimpleName(), exception.getMessage());
    }
}
