package com.englishapp.dto.practice;

import java.util.List;

public record ResumablePracticeResponse(
        Integer sessionId,
        String topicName,
        List<PracticeQuestionResponse> questions,
        List<PracticeQuestionDetailResponse> answers) {
}
