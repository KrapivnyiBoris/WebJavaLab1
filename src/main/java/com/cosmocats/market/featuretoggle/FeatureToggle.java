package com.cosmocats.market.featuretoggle;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a public method of a Spring bean that may run only while the given feature is enabled
 * (see {@link FeatureToggleAspect}). Calls from inside the same class bypass the proxy and are not checked.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface FeatureToggle {

    FeatureToggles value();
}
