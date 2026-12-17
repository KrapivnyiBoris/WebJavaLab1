package com.cosmocats.market.featuretoggle;

import lombok.Getter;
import lombok.Setter;

/** One entry of {@code feature.<name>.enabled} in application.yml. */
@Getter
@Setter
public class FeatureFlag {

    private boolean enabled;
}
