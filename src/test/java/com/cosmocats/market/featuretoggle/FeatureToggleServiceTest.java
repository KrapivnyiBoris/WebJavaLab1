package com.cosmocats.market.featuretoggle;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FeatureToggleServiceTest {

    private final FeatureToggleService service =
            new FeatureToggleService(Map.of("cosmoCats", true, "kittyProducts", false));

    @Test
    void shouldReportFeatureEnabledWhenConfiguredAsEnabled() {
        assertThat(service.isEnabled(FeatureToggles.COSMO_CATS)).isTrue();
    }

    @Test
    void shouldReportFeatureDisabledWhenConfiguredAsDisabled() {
        assertThat(service.isEnabled(FeatureToggles.KITTY_PRODUCTS)).isFalse();
    }

    @Test
    void shouldTreatFeatureAsDisabledWhenItIsNotConfigured() {
        FeatureToggleService emptyService = new FeatureToggleService(Map.of());

        assertThat(emptyService.isEnabled(FeatureToggles.COSMO_CATS)).isFalse();
    }

    @Test
    void shouldSwitchFeatureAtRuntime() {
        service.disable(FeatureToggles.COSMO_CATS);
        assertThat(service.isEnabled(FeatureToggles.COSMO_CATS)).isFalse();

        service.enable(FeatureToggles.KITTY_PRODUCTS);
        assertThat(service.isEnabled(FeatureToggles.KITTY_PRODUCTS)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"cosmoCats", "cosmo-cats", "COSMO_CATS", "cosmocats"})
    void shouldMatchConfiguredNameRegardlessOfNotation(String configuredName) {
        FeatureToggleService configuredService = new FeatureToggleService(Map.of(configuredName, true));

        assertThat(configuredService.isEnabled(FeatureToggles.COSMO_CATS)).isTrue();
    }
}
