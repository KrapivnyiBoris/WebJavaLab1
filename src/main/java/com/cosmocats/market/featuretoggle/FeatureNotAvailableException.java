package com.cosmocats.market.featuretoggle;

import lombok.Getter;

/** Thrown when a method guarded by {@link FeatureToggle} is called while its feature is switched off. */
@Getter
public class FeatureNotAvailableException extends RuntimeException {

    private final FeatureToggles feature;

    public FeatureNotAvailableException(FeatureToggles feature) {
        super("Feature '%s' is not available in this environment".formatted(feature.getFeatureName()));
        this.feature = feature;
    }
}
