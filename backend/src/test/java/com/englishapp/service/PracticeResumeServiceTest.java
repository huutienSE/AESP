package com.englishapp.service;

import com.englishapp.dto.practice.CommitPracticeRequest;
import com.englishapp.entity.Feedback;
import com.englishapp.entity.PracticeAnswer;
import com.englishapp.entity.PracticeQuestion;
import com.englishapp.entity.PracticeSession;
import com.englishapp.entity.Question;
import com.englishapp.entity.Topic;
import com.englishapp.entity.User;
import com.englishapp.entity.enums.SessionType;
import com.englishapp.mapper.PracticeMapper;
import com.englishapp.repositoty.PracticeAnswerRepository;
import com.englishapp.repositoty.PracticeQuestionRepository;
import com.englishapp.repositoty.PracticeSessionRepository;
import com.englishapp.service.impl.PracticeServiceImpl;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.*;

class PracticeResumeServiceTest {
    private static final String LOOKUP =
            "findFirstByUser_UserIdAndTopic_TopicIdAndSessionTypeAndEndedTimeIsNullOrderByStartedTimeDescSessionIdDesc";

    @Test
    void restoresAssignedQuestionsAndSavedFeedbackWithoutCreatingASession() {
        PracticeSession session = session();
        PracticeQuestion first = question(session, 10);
        PracticeQuestion next = question(session, 20);
        var sessions = repository(PracticeSessionRepository.class, (method, args) -> {
            assertEquals(LOOKUP, method);
            assertArrayEquals(new Object[]{7, 4, SessionType.PRACTICE}, args);
            return Optional.of(session);
        });
        var service = serviceWith(sessions, List.of(next, first), List.of(answer(first)));

        var result = service.getInProgressPractice(4, 7);

        assertEquals(42, result.sessionId());
        assertEquals("Travel", result.topicName());
        assertEquals(List.of(10, 20), result.questions().stream().map(q -> q.getQuestionId()).toList());
        assertEquals(1, result.answers().size());
        assertEquals(10, result.answers().getFirst().getQuestionId());
        assertEquals("Saved answer", result.answers().getFirst().getUserAnswer());
        assertEquals("Saved feedback", result.answers().getFirst().getFeedback());
        assertEquals(75, result.answers().getFirst().getScore());
        assertNull(session.getEndedTime());
    }

    @Test
    void doesNotReadAnswersWhenTheLearnerAndTopicScopedLookupDoesNotMatch() {
        var sessions = repository(PracticeSessionRepository.class, (method, args) -> {
            assertEquals(LOOKUP, method);
            assertArrayEquals(new Object[]{8, 4, SessionType.PRACTICE}, args);
            return Optional.empty();
        });
        // Missing dependencies make any unscoped fallback read fail the test.
        var service = new PracticeServiceImpl(null, null, null, sessions, null,
                null, null, null, null, null, null);

        assertNull(service.getInProgressPractice(4, 8));
    }

    @Test
    void completingAPartialSessionStillUsesOnlyScoredAnswers() {
        PracticeSession session = session();
        PracticeQuestion first = question(session, 10);
        PracticeQuestion next = question(session, 20);
        var saved = new AtomicReference<PracticeSession>();
        var sessions = repository(PracticeSessionRepository.class, (method, args) -> switch (method) {
            case "findById" -> {
                assertEquals(42, args[0]);
                yield Optional.of(session);
            }
            case "save" -> {
                saved.set((PracticeSession) args[0]);
                yield args[0];
            }
            default -> throw new AssertionError(method);
        });
        var service = serviceWith(sessions, List.of(first, next), List.of(answer(first)));
        var request = new CommitPracticeRequest();
        request.setSessionId(42);

        var result = service.commitPractice(request, 7);

        assertEquals(75, result.getScore());
        assertEquals(1, result.getAnsweredQuestions());
        assertEquals(2, result.getTotalQuestions());
        assertNotNull(session.getEndedTime());
        assertSame(session, saved.get());
    }

    private static PracticeService serviceWith(PracticeSessionRepository sessions, List<PracticeQuestion> assigned,
                                               List<PracticeAnswer> saved) {
        var questions = repository(PracticeQuestionRepository.class, (method, args) -> {
            assertEquals("findBySession_SessionId", method);
            assertEquals(42, args[0]);
            return assigned;
        });
        var answers = repository(PracticeAnswerRepository.class, (method, args) -> {
            assertEquals("findBySessionWithDetails", method);
            assertEquals(42, args[0]);
            return saved;
        });
        return new PracticeServiceImpl(questions, null, null, sessions, answers,
                null, Mappers.getMapper(PracticeMapper.class), null, null, null, null);
    }

    private static <T> T repository(Class<T> type, BiFunction<String, Object[], Object> invoke) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> invoke.apply(method.getName(), args)));
    }

    private static PracticeSession session() {
        var user = new User();
        user.setUserId(7);
        var topic = new Topic();
        topic.setTopicId(4);
        topic.setTopicName("Travel");
        var session = new PracticeSession();
        session.setSessionId(42);
        session.setUser(user);
        session.setTopic(topic);
        session.setSessionType(SessionType.PRACTICE);
        return session;
    }

    private static PracticeQuestion question(PracticeSession session, int questionId) {
        var question = new Question();
        question.setQuestionId(questionId);
        question.setDescription("Question " + questionId);
        return new PracticeQuestion(session, question);
    }

    private static PracticeAnswer answer(PracticeQuestion question) {
        var feedback = new Feedback();
        feedback.setFeedbackText("Saved feedback");
        feedback.setOverallScore(75);
        var answer = new PracticeAnswer();
        answer.setPracticeQuestion(question);
        answer.setUserAnswer("Saved answer");
        answer.setFeedback(feedback);
        return answer;
    }
}
