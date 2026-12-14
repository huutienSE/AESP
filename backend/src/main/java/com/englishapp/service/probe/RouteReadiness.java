package com.englishapp.service.probe;

import java.util.ArrayList;
import java.util.List;

public record RouteReadiness(
        boolean controlResponseOk,
        boolean distinctRoutes,
        boolean methodPreserved,
        Long versionStep,
        List<String> blockers) {

    public RouteReadiness {
        blockers = List.copyOf(blockers);
    }

    public static RouteReadiness evaluate(
            ProbeRoute current, ProbeRoute retired, ProbeRoute control, String controlResponse) {
        boolean controlOk = "ok".equals(controlResponse);
        boolean distinct = List.of(current, retired, control).stream()
                .map(ProbeRoute::requestLine).distinct().count() == 3;
        boolean sameMethod = current.method().equals(retired.method());
        Long step = current.release() > 0 && retired.release() > 0
                ? (long) current.release() - retired.release() : null;

        List<String> blockers = new ArrayList<>();
        if (step == null) {
            blockers.add("missing-release-version");
        } else if (step != 1) {
            blockers.add("non-sequential-release");
        }
        if (!sameMethod) {
            blockers.add("method-changed");
        }
        if (!controlOk) {
            blockers.add("control-response");
        }
        if (!distinct) {
            blockers.add("duplicate-route");
        }
        return new RouteReadiness(controlOk, distinct, sameMethod, step, blockers);
    }

    public boolean ready() {
        return blockers.isEmpty();
    }
}
