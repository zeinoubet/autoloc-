package tn.esprit.elabed_zeineb_4cce11.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Aspect de mesure de performance pour les méthodes de la couche service.
 */
@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    private static final long SLOW_EXECUTION_THRESHOLD_MS = 1000L;

    /**
     * Mesure la durée d'exécution de chaque méthode du package service,
     * journalise le temps écoulé et signale les exécutions dépassant 1000 ms.
     */
    @Around("execution(* tn.esprit.elabed_zeineb_4cce11.service..*.*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedTime = System.currentTimeMillis() - startTime;
            String methodName = joinPoint.getSignature().toShortString();
            log.info("Temps d'exécution de {} : {} ms", methodName, elapsedTime);
            if (elapsedTime > SLOW_EXECUTION_THRESHOLD_MS) {
                log.warn("Méthode lente détectée : {} a mis {} ms (> {} ms)",
                        methodName, elapsedTime, SLOW_EXECUTION_THRESHOLD_MS);
            }
        }
    }
}
