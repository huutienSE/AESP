package com.englishapp.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
final class LivingDocsRouteProbeController {
    @GetMapping("/livingdocs/route-probe-v2")
    public String probeStatus() {
        return "ok";
    }

    @GetMapping("/livingdocs/route-probe-control")
    public String probeControl() {
        return "ok";
    }
}
