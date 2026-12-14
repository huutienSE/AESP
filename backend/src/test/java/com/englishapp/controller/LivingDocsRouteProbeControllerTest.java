package com.englishapp.controller;

import com.englishapp.service.impl.RouteStatusServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LivingDocsRouteProbeControllerTest {
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new LivingDocsRouteProbeController(new RouteStatusServiceImpl())).build();

    @Test
    void stableReadinessRouteReturnsAnEligibleMigrationReport() throws Exception {
        mvc.perform(get("/livingdocs/migration-readiness").accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string(containsString("route.current=GET /livingdocs/migration-readiness")))
                .andExpect(content().string(containsString("migration.status=ready")));
    }

    @Test
    void retiredV5RouteHasNoHandler() throws Exception {
        mvc.perform(get("/livingdocs/route-probe-v5")).andExpect(status().isNotFound());
    }

    @Test
    void controlEndpointRemainsUnchanged() throws Exception {
        mvc.perform(get("/livingdocs/route-probe-control"))
                .andExpect(status().isOk()).andExpect(content().string("ok"));
    }
}
