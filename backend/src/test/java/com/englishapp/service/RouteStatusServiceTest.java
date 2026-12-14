package com.englishapp.service;

import com.englishapp.service.impl.RouteStatusServiceImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RouteStatusServiceTest {
    private final RouteStatusService service = new RouteStatusServiceImpl();

    @Test
    void reportKeepsLegacyFieldsAndShowsExplicitReleaseStep() {
        String report = service.report("ok");
        assertTrue(report.contains("version=6\nstatus=ok"));
        assertTrue(report.contains("migration.from=GET /livingdocs/route-probe-v5"));
        assertTrue(report.contains("migration.to=GET /livingdocs/migration-readiness"));
        assertTrue(report.contains("migration.version-step=1"));
        assertTrue(report.contains("migration.method-preserved=true"));
        assertFalse(report.contains("migration.blocker="));
    }

    @Test
    void failedControlCheckExplainsWhyMigrationNeedsReview() {
        String report = service.report("failed");
        assertTrue(report.contains("status=degraded\ncheck.control-response=fail"));
        assertTrue(report.contains("migration.status=needs-review\nmigration.blocker=control-response"));
    }
}
