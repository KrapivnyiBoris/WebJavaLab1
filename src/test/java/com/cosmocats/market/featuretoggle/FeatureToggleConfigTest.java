package com.cosmocats.market.featuretoggle;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class FeatureToggleConfigTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner().withUserConfiguration(FeatureToggleConfig.class);

    @Test
    void shouldLoadFlagsFromFeaturePropertiesWhenTheyAreConfigured() {
        contextRunner
                .withPropertyValues("feature.cosmoCats.enabled=true", "feature.kittyProducts.enabled=false")
                .run(context -> {
                    FeatureToggleService service = context.getBean(FeatureToggleService.class);

                    assertThat(service.isEnabled(FeatureToggles.COSMO_CATS)).isTrue();
                    assertThat(service.isEnabled(FeatureToggles.KITTY_PRODUCTS)).isFalse();
                });
    }

    @Test
    void shouldDisableAllFeaturesWhenNothingIsConfigured() {
        contextRunner.run(context -> {
            FeatureToggleService service = context.getBean(FeatureToggleService.class);

            assertThat(service.isEnabled(FeatureToggles.COSMO_CATS)).isFalse();
            assertThat(service.isEnabled(FeatureToggles.KITTY_PRODUCTS)).isFalse();
        });
    }
}
