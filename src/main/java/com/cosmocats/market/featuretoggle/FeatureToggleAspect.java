package com.cosmocats.market.featuretoggle;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Lets a method annotated with {@link FeatureToggle} run only when its feature is enabled, otherwise throws
 * {@link FeatureNotAvailableException}. Stateless and as cheap as possible: one map lookup per call.
 * The pointcut is limited to the annotation, so no other method is touched.
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class FeatureToggleAspect {

    private final FeatureToggleService featureToggleService;

    @Around("@annotation(featureToggle)")
    public Object checkFeatureToggle(ProceedingJoinPoint joinPoint, FeatureToggle featureToggle) throws Throwable {
        FeatureToggles feature = featureToggle.value();
        if (!featureToggleService.isEnabled(feature)) {
            log.warn("Feature '{}' is disabled, rejecting call of {}", feature.getFeatureName(),
                    joinPoint.getSignature().toShortString());
            throw new FeatureNotAvailableException(feature);
        }
        return joinPoint.proceed();
    }
}
