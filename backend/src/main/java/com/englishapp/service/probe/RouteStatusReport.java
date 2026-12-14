package com.englishapp.service.probe;

import java.util.StringJoiner;

public record RouteStatusReport(
        ProbeRoute current, ProbeRoute retired, ProbeRoute control, RouteReadiness readiness) {

    public String asText() {
        var lines = new StringJoiner("\n");
        lines.add("probe=route-status");
        lines.add("version=" + current.release());
        lines.add("status=" + (readiness.controlResponseOk() && readiness.distinctRoutes() ? "ok" : "degraded"));
        lines.add("check.control-response=" + outcome(readiness.controlResponseOk()));
        lines.add("check.distinct-routes=" + outcome(readiness.distinctRoutes()));
        lines.add(current.reportLine());
        lines.add(retired.reportLine());
        lines.add(control.reportLine());
        lines.add("migration.from=" + retired.requestLine());
        lines.add("migration.to=" + current.requestLine());
        lines.add("migration.version-step=" + (readiness.versionStep() == null ? "unknown" : readiness.versionStep()));
        lines.add("migration.method-preserved=" + readiness.methodPreserved());
        lines.add("migration.status=" + (readiness.ready() ? "ready" : "needs-review"));
        readiness.blockers().forEach(reason -> lines.add("migration.blocker=" + reason));
        return lines.toString();
    }

    private static String outcome(boolean passed) {
        return passed ? "pass" : "fail";
    }
}
