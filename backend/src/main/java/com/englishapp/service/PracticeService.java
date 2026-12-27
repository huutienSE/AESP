package com.englishapp.service;

import com.englishapp.dto.practice.*;
import com.englishapp.dto.practice.PracticeHistoryResponse;
import com.englishapp.dto.Question.QuestionResponse;
import com.englishapp.dto.practice.PracticeSessionDetailResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface PracticeService {

    ResumablePracticeResponse getInProgressPractice(Integer topicId, Integer userId);

    List<PracticeHistoryResponse> getPracticeHistory(Integer userId);

    PracticeSessionDetailResponse getSessionDetail(Integer sessionId,
                                                   Integer userId);

//    // huutienSE25
    StartPracticeResponse startPractice(Integer topicId, Integer userId);

    PracticeQuestionDetailResponse answerQuestion(Integer userId, Integer sessionId, AnswerRequest request);

    CommitPracticeResponse commitPractice(CommitPracticeRequest request, Integer userId);
}
