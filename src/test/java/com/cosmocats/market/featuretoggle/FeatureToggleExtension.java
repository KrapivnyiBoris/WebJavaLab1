package com.cosmocats.market.featuretoggle;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.AnnotationSupport;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * The Spring context is created once per test class, so a flag cannot be changed through application.yml between
 * the tests of that class. This extension changes the flag in the {@link FeatureToggleService} of the running
 * context before each test ({@link EnableFeatureToggle} / {@link DisableFeatureToggle}) and puts the previous value
 * back after it, so the tests stay independent of each other. Use it together with a Spring test.
 */
public class FeatureToggleExtension implements BeforeEachCallback, AfterEachCallback {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(FeatureToggleExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        FeatureToggleService service = featureToggleService(context);
        AnnotationSupport.findAnnotation(context.getTestMethod(), EnableFeatureToggle.class)
                .ifPresent(annotation -> switchFeature(context, service, annotation.value(), true));
        AnnotationSupport.findAnnotation(context.getTestMethod(), DisableFeatureToggle.class)
                .ifPresent(annotation -> switchFeature(context, service, annotation.value(), false));
    }

    @Override
    public void afterEach(ExtensionContext context) {
        FeatureToggleService service = featureToggleService(context);
        ExtensionContext.Store store = context.getStore(NAMESPACE);
        for (FeatureToggles feature : FeatureToggles.values()) {
            Boolean previouslyEnabled = store.remove(feature, Boolean.class);
            if (previouslyEnabled != null) {
                setFeature(service, feature, previouslyEnabled);
            }
        }
    }

    private void switchFeature(ExtensionContext context, FeatureToggleService service, FeatureToggles feature,
            boolean enabled) {
        context.getStore(NAMESPACE).put(feature, service.isEnabled(feature));
        setFeature(service, feature, enabled);
    }

    private void setFeature(FeatureToggleService service, FeatureToggles feature, boolean enabled) {
        if (enabled) {
            service.enable(feature);
        } else {
            service.disable(feature);
        }
    }

    private FeatureToggleService featureToggleService(ExtensionContext context) {
        return SpringExtension.getApplicationContext(context).getBean(FeatureToggleService.class);
    }
}
