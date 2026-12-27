package com.englishapp.controller;

import com.englishapp.common.ApiResponse;
import com.englishapp.dto.practice.*;
import com.englishapp.security.UserPrincipal;
import com.englishapp.service.PracticeService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor

public class PracticeController {

    private final PracticeService practiceService;

    @GetMapping("/api/user/practice/in-progress")
    public ApiResponse<ResumablePracticeResponse> getInProgressPractice(
            @RequestParam Integer topicId, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        var session = practiceService.getInProgressPractice(topicId, userPrincipal.getUserId());
        return new ApiResponse<>(true, session, "In-progress practice lookup completed");
    }

    @PostMapping("/api/user/practice/start")
    public ApiResponse<StartPracticeResponse> startPractice(@RequestBody StartPracticeRequest request, @AuthenticationPrincipal UserPrincipal userPrincipal) {

        StartPracticeResponse response = practiceService.startPractice(request.getTopicId(), userPrincipal.getUserId());

        return new ApiResponse<>(true, response, "Start practice successfully");
    }

    @PostMapping("/api/user/practice/{sessionId}/answers")
    public ApiResponse<PracticeQuestionDetailResponse> answerQuestion(@PathVariable Integer sessionId, @RequestBody AnswerRequest request, @AuthenticationPrincipal UserPrincipal userPrincipal) {

        PracticeQuestionDetailResponse response = practiceService.answerQuestion(userPrincipal.getUserId(), sessionId, request);

        return new ApiResponse<>(true, response, "Answer question successfully");
    }

    @PostMapping("/api/user/practice/commit")
    public ApiResponse<CommitPracticeResponse> commitPractice(@RequestBody CommitPracticeRequest request, @AuthenticationPrincipal UserPrincipal userPrincipal) {

        CommitPracticeResponse response = practiceService.commitPractice(request, userPrincipal.getUserId());

        return new ApiResponse<>(true, response, "Commit practice successfully");
    }

    @GetMapping("/api/user/practice/history")
    public ApiResponse<List<PracticeHistoryResponse>> getHistory(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<PracticeHistoryResponse> practiceHistoryResponseList = practiceService.getPracticeHistory(userPrincipal.getUserId());

        return new ApiResponse<>(true, practiceHistoryResponseList, "Get history successfully");

    }

    @GetMapping("/api/user/practice/session/{sessionId}")
    public ApiResponse<PracticeSessionDetailResponse> getSessionDetail(@PathVariable Integer sessionId,
                                                                       @AuthenticationPrincipal UserPrincipal userPrincipal) {

        return new ApiResponse<>(true, practiceService.getSessionDetail(sessionId,
                userPrincipal.getUserId()), "Get session detail successfully");
    }


}
