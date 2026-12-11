package com.englishapp;

final class GateBAnalysisProbe {
    static String processingMode(boolean pullRequest) {
        return pullRequest ? "PR_VERIFICATION" : "OFFICIAL_PROCESSING";
    }
}
