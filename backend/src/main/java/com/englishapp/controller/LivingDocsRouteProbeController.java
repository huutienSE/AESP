package com.englishapp.controller;

import java.util.List;
import java.util.StringJoiner;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
final class LivingDocsRouteProbeController {
    private static final String CONTROL_RESPONSE = "ok";

    private static final ProbeRoute CURRENT_STATUS = new ProbeRoute(
            "GET", "/livingdocs/route-probe-v4", RouteState.CURRENT);
    private static final ProbeRoute PREVIOUS_STATUS = new ProbeRoute(
            "GET", "/livingdocs/route-probe-v3", RouteState.RETIRED);
    private static final ProbeRoute CONTROL = new ProbeRoute(
            "GET", "/livingdocs/route-probe-control", RouteState.STABLE);

    /**
     * Reports the current probe route and the migration status of the old route.
     * The report describes this controller's contract and its control response.
     */
    @GetMapping("/livingdocs/route-probe-v4")
    public String probeStatus() {
        var routes = List.of(CURRENT_STATUS, PREVIOUS_STATUS, CONTROL);
        var checks = new ProbeChecks(
                CONTROL_RESPONSE.equals(probeControl()),
                hasDistinctRoutes(routes));
        String versionPrefix = "/livingdocs/route-probe-v";
        String currentPath = CURRENT_STATUS.path();
        String previousPath = PREVIOUS_STATUS.path();
        boolean versionedPaths = currentPath.startsWith(versionPrefix) && previousPath.startsWith(versionPrefix);
        long versionStep = 0;
        if (versionedPaths) {
            try {
                int currentVersion = Integer.parseInt(currentPath.substring(versionPrefix.length()));
                int previousVersion = Integer.parseInt(previousPath.substring(versionPrefix.length()));
                versionedPaths = currentVersion > 0 && previousVersion > 0;
                versionStep = (long) currentVersion - previousVersion;
            } catch (NumberFormatException invalidVersion) {
                versionedPaths = false;
            }
        }

        boolean methodPreserved = CURRENT_STATUS.method().equals(PREVIOUS_STATUS.method());
        boolean migrationReady = versionedPaths && versionStep == 1 && methodPreserved
                && checks.controlResponseOk() && checks.distinctRoutes();

        var report = new StringJoiner("\n");
        report.add(formatStatus(routes, checks));
        report.add("migration.from=" + PREVIOUS_STATUS.requestLine());
        report.add("migration.to=" + CURRENT_STATUS.requestLine());
        report.add("migration.version-step=" + (versionedPaths ? Long.toString(versionStep) : "unknown"));
        report.add("migration.method-preserved=" + methodPreserved);
        report.add("migration.status=" + (migrationReady ? "ready" : "needs-review"));
        return report.toString();
    }

    @GetMapping("/livingdocs/route-probe-control")
    public String probeControl() {
        return "ok";
    }

    private static boolean hasDistinctRoutes(List<ProbeRoute> routes) {
        long distinctRequests = routes.stream()
                .map(ProbeRoute::requestLine)
                .distinct()
                .count();
        return distinctRequests == routes.size();
    }

    private static String formatStatus(List<ProbeRoute> routes, ProbeChecks checks) {
        var lines = new StringJoiner("\n");
        lines.add("probe=route-status");
        lines.add("version=4");
        lines.add("status=" + checks.status());
        lines.add("check.control-response=" + (checks.controlResponseOk() ? "pass" : "fail"));
        lines.add("check.distinct-routes=" + (checks.distinctRoutes() ? "pass" : "fail"));
        for (ProbeRoute route : routes) {
            lines.add("route." + route.state().label + "=" + route.requestLine());
        }
        return lines.toString();
    }

    private enum RouteState {
        CURRENT("current"),
        RETIRED("retired"),
        STABLE("stable");

        private final String label;

        RouteState(String label) {
            this.label = label;
        }
    }

    private record ProbeRoute(String method, String path, RouteState state) {
        String requestLine() {
            return method + " " + path;
        }
    }

    private record ProbeChecks(boolean controlResponseOk, boolean distinctRoutes) {
        String status() {
            return controlResponseOk && distinctRoutes ? "ok" : "degraded";
        }
    }
}
