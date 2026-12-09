package com.cosmocats.market.service;

import java.util.List;

import com.cosmocats.market.featuretoggle.FeatureToggle;
import com.cosmocats.market.featuretoggle.FeatureToggles;
import org.springframework.stereotype.Service;

import com.cosmocats.market.domain.CosmoCat;

@Service
public class CosmoCatService {

    /** Available only while {@code feature.cosmoCats.enabled} is true. */
    @FeatureToggle(FeatureToggles.COSMO_CATS)
    public List<CosmoCat> getCosmoCats() {
        return List.of(new CosmoCat("Luna"), new CosmoCat("Nebula"), new CosmoCat("Comet"));
    }
}
