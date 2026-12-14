package com.englishapp.service.impl;

import com.englishapp.service.RouteStatusService;
import com.englishapp.service.probe.ProbeRoute;
import com.englishapp.service.probe.RouteReadiness;
import com.englishapp.service.probe.RouteStatusReport;
import org.springframework.stereotype.Service;

@Service
public final class RouteStatusServiceImpl implements RouteStatusService {
    private static final ProbeRoute CURRENT = new ProbeRoute(
            "GET", "/livingdocs/migration-readiness", ProbeRoute.State.CURRENT, 6);
    private static final ProbeRoute RETIRED = new ProbeRoute(
            "GET", "/livingdocs/route-probe-v5", ProbeRoute.State.RETIRED, 5);
    private static final ProbeRoute CONTROL = new ProbeRoute(
            "GET", "/livingdocs/route-probe-control", ProbeRoute.State.STABLE, 0);

    @Override
    public String report(String controlResponse) {
        RouteReadiness readiness = RouteReadiness.evaluate(CURRENT, RETIRED, CONTROL, controlResponse);
        return new RouteStatusReport(CURRENT, RETIRED, CONTROL, readiness).asText();
    }
}
