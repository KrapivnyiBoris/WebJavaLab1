package com.cosmocats.market.featuretoggle;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.env.Environment;

/**
 * Enables Spring AOP proxies and builds the {@link FeatureToggleService} from the {@code feature.*} section of the
 * active environment (application.yml plus the profile specific overrides).
 */
@Configuration
@EnableAspectJAutoProxy
public class FeatureToggleConfig {

    static final String PROPERTY_PREFIX = "feature";

    @Bean
    public FeatureToggleService featureToggleService(Environment environment) {
        Map<String, FeatureFlag> configuredFlags = Binder.get(environment)
                .bind(PROPERTY_PREFIX, Bindable.mapOf(String.class, FeatureFlag.class))
                .orElseGet(Map::of);

        Map<String, Boolean> initialToggles = new HashMap<>();
        configuredFlags.forEach((name, flag) -> initialToggles.put(name, flag.isEnabled()));
        return new FeatureToggleService(initialToggles);
    }
}
