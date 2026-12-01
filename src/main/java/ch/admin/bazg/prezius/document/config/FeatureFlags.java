package ch.admin.bazg.prezius.document.config;

import org.togglz.core.Feature;
import org.togglz.core.annotation.Label;

public enum FeatureFlags implements Feature {

    @Label("DFEA-3981 EMK Improvement")
    PREZIUS_DFEA_3981_EMK_IMPROVEMENT,

    @Label("PREZIUS_3_0")
    PREZIUS_3_0,

    @Label("DFEA-3318 Begleitdokumente")
    DFEA_3318_BEGLEITDOKUMENTE,

}
