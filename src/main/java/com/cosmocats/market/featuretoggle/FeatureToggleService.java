package com.cosmocats.market.featuretoggle;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory registry of feature flags. The initial values come from application.yml (per environment/profile),
 * the map is concurrent so a flag can also be switched at runtime, e.g. by tests, without reloading the context.
 * A feature that is not configured at all is treated as disabled.
 */
public class FeatureToggleService {

    private final Map<String, Boolean> toggles = new ConcurrentHashMap<>();

    public FeatureToggleService(Map<String, Boolean> initialToggles) {
        initialToggles.forEach((name, enabled) -> toggles.put(normalize(name), enabled));
    }

    public boolean isEnabled(FeatureToggles feature) {
        return toggles.getOrDefault(normalize(feature.getFeatureName()), false);
    }

    public void enable(FeatureToggles feature) {
        toggles.put(normalize(feature.getFeatureName()), true);
    }

    public void disable(FeatureToggles feature) {
        toggles.put(normalize(feature.getFeatureName()), false);
    }

    /** {@code cosmoCats}, {@code cosmo-cats} and {@code COSMO_CATS} all refer to the same flag. */
    private static String normalize(String name) {
        return name.replaceAll("[-_.]", "").toLowerCase(Locale.ROOT);
    }
}
