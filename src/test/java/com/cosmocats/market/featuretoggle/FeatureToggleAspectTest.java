package com.cosmocats.market.featuretoggle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.cosmocats.market.domain.CosmoCat;
import com.cosmocats.market.service.CosmoCatService;

/**
 * Runs {@link CosmoCatService} behind a real Spring AOP proxy with the real application.yml (flags:
 * cosmoCats=true, kittyProducts=false). The order of the tests is fixed on purpose: the third test proves that the
 * extension restored the flags changed by the first two.
 */
@SpringJUnitConfig(classes = FeatureToggleAspectTest.TestConfig.class,
        initializers = ConfigDataApplicationContextInitializer.class)
@ExtendWith(FeatureToggleExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FeatureToggleAspectTest {

    @Configuration
    @Import({FeatureToggleConfig.class, FeatureToggleAspect.class, CosmoCatService.class})
    static class TestConfig {
    }

    @Autowired
    private CosmoCatService cosmoCatService;

    @Autowired
    private FeatureToggleService featureToggleService;

    @Test
    @Order(1)
    @EnableFeatureToggle(FeatureToggles.COSMO_CATS)
    void shouldReturnCosmoCatsWhenFeatureIsEnabled() {
        assertThat(AopUtils.isAopProxy(cosmoCatService)).isTrue();

        assertThat(cosmoCatService.getCosmoCats())
                .extracting(CosmoCat::name)
                .containsExactly("Luna", "Nebula", "Comet");
    }

    @Test
    @Order(2)
    @DisableFeatureToggle(FeatureToggles.COSMO_CATS)
    void shouldThrowFeatureNotAvailableExceptionWhenFeatureIsDisabled() {
        assertThatThrownBy(() -> cosmoCatService.getCosmoCats())
                .isInstanceOf(FeatureNotAvailableException.class)
                .hasMessage("Feature 'cosmoCats' is not available in this environment");
    }

    @Test
    @Order(3)
    void shouldRestoreFlagsFromApplicationYmlAfterPreviousTests() {
        assertThat(featureToggleService.isEnabled(FeatureToggles.COSMO_CATS)).isTrue();
        assertThat(featureToggleService.isEnabled(FeatureToggles.KITTY_PRODUCTS)).isFalse();
        assertThat(cosmoCatService.getCosmoCats()).isNotEmpty();
    }

    @Test
    @Order(4)
    @EnableFeatureToggle(FeatureToggles.KITTY_PRODUCTS)
    @DisableFeatureToggle(FeatureToggles.COSMO_CATS)
    void shouldNotEnableOtherFeatureWhenAnotherFeatureIsSwitchedOn() {
        assertThatThrownBy(() -> cosmoCatService.getCosmoCats())
                .isInstanceOf(FeatureNotAvailableException.class);
    }
}
