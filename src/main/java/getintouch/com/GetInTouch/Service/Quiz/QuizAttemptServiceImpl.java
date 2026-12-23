package getintouch.com.GetInTouch.Service.Quiz;

import getintouch.com.GetInTouch.DTO.Quiz.*;
import getintouch.com.GetInTouch.Entity.Question.Question;
import getintouch.com.GetInTouch.Entity.Quiz.*;
import getintouch.com.GetInTouch.Entity.User.User;
import getintouch.com.GetInTouch.Exception.BadRequestException;
import getintouch.com.GetInTouch.Exception.ResourceNotFoundException;
import getintouch.com.GetInTouch.Mapper.QuizAttemptMapper;
import getintouch.com.GetInTouch.Repository.QuizAttemptAnswerRepository;
import getintouch.com.GetInTouch.Repository.QuizAttemptRepository;
import getintouch.com.GetInTouch.Repository.QuizRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;




import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Transactional
public class QuizAttemptServiceImpl implements QuizAttemptService {

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAttemptAnswerRepository answerRepository;
    private final QuizAttemptMapper mapper;

    /* ================= SUBMIT QUIZ ================= */




    @Override
    @Transactional
    public QuizSubmitResponseDto submitQuiz(QuizSubmitRequestDto request) {

        // 1. Validate request
        if (request == null || request.getAttemptId() == null) {
            throw new BadRequestException("Attempt ID is required");
        }

        if (request.getAnswers() == null) {
            throw new BadRequestException("Answers cannot be null");
        }

        // 2. Find quiz attempt
        QuizAttempt attempt = attemptRepository.findById(request.getAttemptId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Attempt not found"));

        // 3. Prevent duplicate submission
        if (attempt.isSubmitted()) {
            throw new BadRequestException("Quiz already submitted");
        }

        // 4. Create answer map
        Map<Long, QuestionAnswerDto> answerMap =
                request.getAnswers()
                        .stream()
                        .collect(Collectors.toMap(
                                QuestionAnswerDto::getQuestionId,
                                a -> a,
                                (a, b) -> {
                                    throw new BadRequestException(
                                            "Duplicate answers for same question");
                                }
                        ));

        // 5. Validate question IDs
        Set<Long> validQuestionIds =
                attempt.getQuiz().getQuestions()
                        .stream()
                        .map(Question::getId)
                        .collect(Collectors.toSet());

        for (Long questionId : answerMap.keySet()) {

            if (questionId == null ||
                    !validQuestionIds.contains(questionId)) {

                throw new BadRequestException("Invalid question ID");
            }
        }

        // 6. Initialize variables
        int score = 0;
        int correct = 0;
        int attempted = 0;

        List<QuizAttemptAnswer> savedAnswers = new ArrayList<>();

        // 7. Check answers
        for (Question q : attempt.getQuiz().getQuestions()) {

            QuestionAnswerDto ans = answerMap.get(q.getId());

            if (ans == null) {
                continue;
            }

            // Get selected indexes
            List<Integer> selectedIndexes = ans.getSelectedIndexes();

            // Handle null
            if (selectedIndexes == null) {
                selectedIndexes = Collections.emptyList();
            }

            // Only one option allowed
            if (selectedIndexes.size() > 1) {
                throw new BadRequestException(
                        "Only one option can be selected for question: " + q.getId()
                );
            }

            // Validate selected option index
            if (!selectedIndexes.isEmpty()) {

                Integer selectedIndex = selectedIndexes.get(0);

                if (selectedIndex == null ||
                        selectedIndex < 0 ||
                        q.getOptions() == null ||
                        selectedIndex >= q.getOptions().size()) {

                    throw new BadRequestException(
                            "Invalid option index for question: " + q.getId()
                    );
                }

                attempted++;
            }

            // Get correct answer
            Set<Integer> correctIndexes = q.getCorrect();

            // Exactly one correct answer
            boolean isCorrect =
                    selectedIndexes.size() == 1 &&
                            correctIndexes != null &&
                            correctIndexes.size() == 1 &&
                            correctIndexes.contains(selectedIndexes.get(0));

            // Calculate marks
            int marks = isCorrect ? q.getMarks() : 0;

            if (isCorrect) {
                score += marks;
                correct++;
            }

            // Build answer entity
            QuizAttemptAnswer answer =
                    QuizAttemptAnswer.builder()
                            .attempt(attempt)
                            .question(q)
                            .selectedIndexes(new ArrayList<>(selectedIndexes))
                            .correct(isCorrect)
                            .marksObtained(marks)
                            .build();

            savedAnswers.add(answer);
        }

        // 8. Save all answers
        List<QuestionResultDto> results = new ArrayList<>();

        if (!savedAnswers.isEmpty()) {

            List<QuizAttemptAnswer> saved =
                    answerRepository.saveAll(savedAnswers);

            for (QuizAttemptAnswer answer : saved) {
                results.add(mapper.toQuestionResult(answer));
            }
        }

        // 9. Calculate wrong answers
        int wrong = attempted - correct;

        // 10. Update attempt
        attempt.setAttemptedQuestions(attempted);
        attempt.setCorrectAnswers(correct);
        attempt.setWrongAnswers(wrong);
        attempt.setScore(score);

        attempt.setTotalMarks(attempt.getQuiz().getTotalMarks());

        // 11. Calculate percentage
        double percentage =
                attempt.getTotalMarks() == 0
                        ? 0.0
                        : (score * 100.0) / attempt.getTotalMarks();

        attempt.setPercentage(percentage);

        // 12. Calculate PASS / FAIL
        attempt.setStatus(
                percentage >= attempt.getQuiz().getPassMarks()
                        ? ResultStatus.PASS
                        : ResultStatus.FAIL
        );

        // 13. Mark attempt submitted
        attempt.setSubmitted(true);
        attempt.setEndTime(OffsetDateTime.now(ZoneOffset.UTC));

        // 14. Save attempt
        attemptRepository.save(attempt);

        // 15. Return response
        if (Boolean.TRUE.equals(attempt.getQuiz().getShowResult())) {

            QuizSubmitResponseDto response =
                    mapper.toResponse(attempt, results);

            response.setShowResult(true);

            return response;
        }

        QuizSubmitResponseDto response = new QuizSubmitResponseDto();

        response.setAttemptId(attempt.getId());
        response.setQuizId(attempt.getQuiz().getId());
        response.setUserId(attempt.getUser().getId());

        response.setShowResult(false);

        response.setMessage(
                "Quiz submitted successfully. Result will be available later."
        );

        return response;
    }




    /* ================= GET BY ATTEMPT ID ================= */

    @Override
    @Transactional
    public QuizSubmitResponseDto getByAttemptId(Long attemptId) {

        QuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Attempt not found"));

        if (attempt.getQuiz().getShowResult()) {

            List<QuestionResultDto> results =
                    answerRepository.findByAttemptIdWithQuestion(attemptId)
                            .stream()
                            .map(mapper::toQuestionResult)
                            .toList();

            return mapper.toResponse(attempt, results);
        }
        return QuizSubmitResponseDto.builder().message("Result will be available later").showResult(false).build();
    }

    /* ================= GET ALL BY USER ================= */

    @Override
    @Transactional
    public List<QuizSubmitResponseDto> getAllByUserId(Long userId) {

        return attemptRepository.findByUserId(userId)
                .stream()
                .map(attempt -> {

                    // ✅ FIXED (avoid N+1 issue)
                    List<QuestionResultDto> results =
                            answerRepository.findByAttemptIdWithQuestion(attempt.getId())
                                    .stream()
                                    .map(mapper::toQuestionResult)
                                    .toList();

                    return mapper.toResponse(attempt, results);
                })
                .toList();
    }

    /* ================= GET ALL BY QUIZ ================= */

    @Override
    public List<QuizSubmitByQuizIdDtu> getAllByQuizId(Long quizId) {

        if (!quizRepository.existsById(quizId)) {
            throw new ResourceNotFoundException("Quiz not found");
        }

        return attemptRepository.findByQuizId(quizId)
                .stream()
                .map(this::setAll)
                .toList();
    }

    @Override
    public Page<QuizSubmitByQuizIdDtu> getAllByQuizId(
            Long quizId, Pageable pageable) {

        if (!quizRepository.existsById(quizId)) {
            throw new ResourceNotFoundException("Quiz not found");
        }

        return attemptRepository.findByQuizId(quizId, pageable)
                .map(this::setAll);
    }

    private QuizSubmitByQuizIdDtu setAll(QuizAttempt attempt) {

        User user = attempt.getUser();

        return QuizSubmitByQuizIdDtu.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .attemptId(attempt.getId())
                .totalScore(attempt.getScore())
                .status(attempt.getStatus())
                .build();
    }
}