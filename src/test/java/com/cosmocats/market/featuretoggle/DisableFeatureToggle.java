package com.cosmocats.market.featuretoggle;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Switches the feature OFF for the annotated test; {@link FeatureToggleExtension} restores it afterwards. */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DisableFeatureToggle {

    FeatureToggles value();
}
