package com.englishapp.service.probe;

import java.util.Locale;

public record ProbeRoute(String method, String path, State state, int release) {
    public enum State { CURRENT, RETIRED, STABLE }

    public String requestLine() {
        return method + " " + path;
    }

    public String reportLine() {
        return "route." + state.name().toLowerCase(Locale.ROOT) + "=" + requestLine();
    }
}
