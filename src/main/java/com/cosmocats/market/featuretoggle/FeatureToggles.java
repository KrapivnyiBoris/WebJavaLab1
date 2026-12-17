package com.cosmocats.market.featuretoggle;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * All known feature toggles. A new feature is added by one new constant here plus one flag under {@code feature.*}
 * in application.yml: the aspect and the service need no changes.
 */
@Getter
@RequiredArgsConstructor
public enum FeatureToggles {

    COSMO_CATS("cosmoCats"),
    KITTY_PRODUCTS("kittyProducts");

    /** Key of the flag under {@code feature.<featureName>.enabled}. */
    private final String featureName;
}
