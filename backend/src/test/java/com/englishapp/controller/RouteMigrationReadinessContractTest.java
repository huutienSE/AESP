package com.englishapp.controller;

import com.englishapp.service.impl.RouteStatusServiceImpl;
import com.englishapp.service.probe.ProbeRoute;
import com.englishapp.service.probe.RouteReadiness;
import com.englishapp.service.probe.RouteStatusReport;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RouteMigrationReadinessContractTest {
    @Test
    void readinessEndpointReturnsTheCompleteTextContract() throws Exception {
        String expectedReport = """
                probe=route-status
                version=6
                status=ok
                check.control-response=pass
                check.distinct-routes=pass
                route.current=GET /livingdocs/migration-readiness
                route.retired=GET /livingdocs/route-probe-v5
                route.stable=GET /livingdocs/route-probe-control
                migration.from=GET /livingdocs/route-probe-v5
                migration.to=GET /livingdocs/migration-readiness
                migration.version-step=1
                migration.method-preserved=true
                migration.status=ready
                """.stripTrailing();
        var mvc = MockMvcBuilders.standaloneSetup(
                new LivingDocsRouteProbeController(new RouteStatusServiceImpl())).build();

        mvc.perform(get("/livingdocs/migration-readiness").accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string(expectedReport));
    }

    @Test
    void needsReviewReportRetainsOneBlockerLinePerFailedCheck() {
        var current = new ProbeRoute("GET", "/livingdocs/migration-readiness", ProbeRoute.State.CURRENT, 6);
        var retired = new ProbeRoute("POST", "/livingdocs/route-probe-v5", ProbeRoute.State.RETIRED, 3);
        var control = new ProbeRoute("GET", "/livingdocs/migration-readiness", ProbeRoute.State.STABLE, 0);
        var readiness = RouteReadiness.evaluate(current, retired, control, "failed");

        var reportLines = new RouteStatusReport(current, retired, control, readiness).asText().lines().toList();
        assertTrue(reportLines.contains("migration.status=needs-review"));

        assertEquals(List.of(
                "migration.blocker=non-sequential-release",
                "migration.blocker=method-changed",
                "migration.blocker=control-response",
                "migration.blocker=duplicate-route"),
                reportLines.stream().filter(line -> line.startsWith("migration.blocker=")).toList());
    }
}
