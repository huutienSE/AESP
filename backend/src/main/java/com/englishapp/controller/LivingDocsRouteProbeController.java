package com.englishapp.controller;

import com.englishapp.service.RouteStatusService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
final class LivingDocsRouteProbeController {
    private static final String CONTROL_RESPONSE = "ok";
    private final RouteStatusService routeStatusService;

    LivingDocsRouteProbeController(RouteStatusService routeStatusService) {
        this.routeStatusService = routeStatusService;
    }

    @GetMapping("/livingdocs/migration-readiness")
    public String probeStatus() {
        return routeStatusService.report(probeControl());
    }

    @GetMapping("/livingdocs/route-probe-control")
    public String probeControl() {
        return CONTROL_RESPONSE;
    }
}
