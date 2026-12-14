package com.englishapp.service.probe;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RouteReadinessTest {
    private static final ProbeRoute CURRENT = new ProbeRoute("GET", "/readiness", ProbeRoute.State.CURRENT, 6);
    private static final ProbeRoute CONTROL = new ProbeRoute("GET", "/control", ProbeRoute.State.STABLE, 0);

    @Test
    void explicitReleasesWorkWithStableRouteNames() {
        var result = RouteReadiness.evaluate(CURRENT,
                new ProbeRoute("GET", "/old", ProbeRoute.State.RETIRED, 5), CONTROL, "ok");
        assertTrue(result.ready());
        assertEquals(1L, result.versionStep());
    }

    @Test
    void reportsAnUnknownStepWhenReleaseIsMissing() {
        var result = RouteReadiness.evaluate(CURRENT,
                new ProbeRoute("GET", "/old", ProbeRoute.State.RETIRED, 0), CONTROL, "ok");
        assertFalse(result.ready());
        assertNull(result.versionStep());
        assertEquals(List.of("missing-release-version"), result.blockers());
    }

    @Test
    void reportsStepMethodAndControlFailuresTogether() {
        var result = RouteReadiness.evaluate(CURRENT,
                new ProbeRoute("POST", "/old", ProbeRoute.State.RETIRED, 3), CONTROL, "degraded");
        assertEquals(List.of("non-sequential-release", "method-changed", "control-response"), result.blockers());
    }

    @Test
    void duplicateRequestLineBlocksMigrationAcrossStates() {
        var result = RouteReadiness.evaluate(CURRENT,
                new ProbeRoute("GET", "/readiness", ProbeRoute.State.RETIRED, 5), CONTROL, "ok");
        assertEquals(List.of("duplicate-route"), result.blockers());
    }
}
