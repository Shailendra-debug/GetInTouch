package getintouch.com.GetInTouch.Service.Quiz.Public;


import getintouch.com.GetInTouch.DTO.Quiz.Public.*;
import getintouch.com.GetInTouch.Entity.Question.Question;
import getintouch.com.GetInTouch.Entity.Quiz.PublicQuizAttempt;
import getintouch.com.GetInTouch.Entity.Quiz.PublicQuizAttemptAnswer;
import getintouch.com.GetInTouch.Entity.Quiz.Quiz;
import getintouch.com.GetInTouch.Entity.Quiz.ResultStatus;
import getintouch.com.GetInTouch.Exception.BadRequestException;
import getintouch.com.GetInTouch.Exception.ResourceNotFoundException;
import getintouch.com.GetInTouch.Repository.PublicQuizAttemptAnswerRepository;
import getintouch.com.GetInTouch.Repository.PublicQuizAttemptRepository;
import getintouch.com.GetInTouch.Repository.QuizRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;


@Service
@RequiredArgsConstructor
public class PublicQuizServiceImpl implements PublicQuizService {

    private final QuizRepository quizRepository;
    private final PublicQuizAttemptRepository attemptRepository;
    private final PublicQuizAttemptAnswerRepository answerRepository;


    // ==========================================
    // 1. START PUBLIC QUIZ
    // ==========================================

    @Override
    @Transactional
    public PublicQuizAttemptResponseDTO startQuiz(
            PublicQuizAttemptRequestDTO request) {

        Quiz quiz = quizRepository.findById(request.getQuizId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Quiz not found"));

        if (quiz.getQuestions() == null ||
                quiz.getQuestions().isEmpty()) {
            throw new BadRequestException("Quiz has no questions");
        }

        PublicQuizAttempt attempt = PublicQuizAttempt.builder()
                .quiz(quiz)
                .name(request.getName().trim())
                .phone(request.getPhone())
                .email(request.getEmail())
                .totalQuestions(quiz.getQuestions().size())
                .attemptedQuestions(0)
                .correctAnswers(0)
                .wrongAnswers(0)
                .score(0)
                .totalMarks(quiz.getTotalMarks())
                .percentage(0.0)
                .startTime(OffsetDateTime.now(ZoneOffset.UTC))
                .submitted(false)
                .build();

        attempt = attemptRepository.save(attempt);

        return toAttemptResponse(attempt);
    }


    // ==========================================
    // 2. SAVE INDIVIDUAL ANSWER
    // ==========================================

    @Override
    @Transactional
    public void saveAnswer(
            Long attemptId,
            SubmitPublicQuizAnswerRequestDTO request) {

        PublicQuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Attempt not found"));

        if (attempt.isSubmitted()) {
            throw new BadRequestException("Quiz already submitted");
        }

        Question question = attempt.getQuiz().getQuestions()
                .stream()
                .filter(q -> q.getId().equals(request.getQuestionId()))
                .findFirst()
                .orElseThrow(() ->
                        new BadRequestException(
                                "Question does not belong to this quiz"));

        List<Integer> selectedIndexes =
                request.getSelectedIndexes() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(request.getSelectedIndexes());

        validateIndexes(question, selectedIndexes);

        PublicQuizAttemptAnswer answer =
                answerRepository.findByAttemptIdAndQuestionId(
                                attemptId, question.getId())
                        .orElseGet(() ->
                                PublicQuizAttemptAnswer.builder()
                                        .attempt(attempt)
                                        .question(question)
                                        .build());

        answer.setSelectedIndexes(selectedIndexes);

        answerRepository.save(answer);
    }


    // ==========================================
    // 3. SUBMIT COMPLETE PUBLIC QUIZ
    // ==========================================

    @Override
    @Transactional
    public PublicQuizSubmitResponseDTO submitQuiz(
            PublicQuizSubmitRequestDTO request) {

        PublicQuizAttempt attempt =
                attemptRepository.findById(request.getAttemptId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Attempt not found"));

        if (attempt.isSubmitted()) {
            throw new BadRequestException("Quiz already submitted");
        }

        Quiz quiz = attempt.getQuiz();

        List<Question> questions = quiz.getQuestions();

        Map<Long, PublicQuizAnswerDTO> answerMap = new HashMap<>();

        if (request.getAnswers() != null) {

            for (PublicQuizAnswerDTO ans : request.getAnswers()) {

                if (answerMap.putIfAbsent(
                        ans.getQuestionId(), ans) != null) {

                    throw new BadRequestException(
                            "Duplicate answers for same question");
                }
            }
        }

        int score = 0;
        int correct = 0;
        int attempted = 0;

        List<PublicQuizAnswerResultDTO> results = new ArrayList<>();

        Set<Long> validQuestionIds = new HashSet<>();

        for (Question question : questions) {

            validQuestionIds.add(question.getId());

            PublicQuizAnswerDTO submittedAnswer =
                    answerMap.get(question.getId());

            PublicQuizAttemptAnswer answer =
                    answerRepository.findByAttemptIdAndQuestionId(
                                    attempt.getId(),
                                    question.getId())
                            .orElseGet(() ->
                                    PublicQuizAttemptAnswer.builder()
                                            .attempt(attempt)
                                            .question(question)
                                            .build());

            List<Integer> selectedIndexes;

            if (submittedAnswer != null) {

                selectedIndexes =
                        submittedAnswer.getSelectedIndexes() == null
                                ? new ArrayList<>()
                                : new ArrayList<>(
                                submittedAnswer.getSelectedIndexes());

            } else {

                selectedIndexes =
                        answer.getSelectedIndexes() == null
                                ? new ArrayList<>()
                                : new ArrayList<>(
                                answer.getSelectedIndexes());
            }

            validateIndexes(question, selectedIndexes);

            boolean isAttempted = !selectedIndexes.isEmpty();

            if (isAttempted) {
                attempted++;
            }

            boolean isCorrect =
                    new HashSet<>(question.getCorrect())
                            .equals(new HashSet<>(selectedIndexes));

            int marks = isCorrect ? question.getMarks() : 0;

            if (isCorrect) {
                correct++;
                score += marks;
            }

            answer.setSelectedIndexes(selectedIndexes);
            answer.setCorrectIndexes(
                    new ArrayList<>(question.getCorrect()));
            answer.setCorrect(isCorrect);
            answer.setMarksObtained(marks);

            answerRepository.save(answer);

            results.add(toAnswerResult(answer));
        }

        if (!validQuestionIds.containsAll(answerMap.keySet())) {
            throw new BadRequestException(
                    "Invalid question found in submission");
        }

        attempt.setAttemptedQuestions(attempted);
        attempt.setCorrectAnswers(correct);
        attempt.setWrongAnswers(attempted - correct);

        attempt.setScore(score);
        attempt.setTotalMarks(quiz.getTotalMarks());

        double percentage =
                attempt.getTotalMarks() == 0
                        ? 0.0
                        : (score * 100.0) / attempt.getTotalMarks();

        attempt.setPercentage(percentage);

        attempt.setStatus(
                percentage >= quiz.getPassMarks()
                        ? ResultStatus.PASS
                        : ResultStatus.FAIL);

        attempt.setSubmitted(true);
        attempt.setEndTime(OffsetDateTime.now(ZoneOffset.UTC));

        attemptRepository.save(attempt);

        if (Boolean.TRUE.equals(quiz.getShowResult())) {
            return toSubmitResponse(attempt, results);
        }

        return PublicQuizSubmitResponseDTO.builder()
                .attemptId(attempt.getId())
                .quizId(quiz.getId())
                .showResult(false)
                .message(
                        "Quiz submitted successfully. " +
                                "Result will be available later.")
                .build();
    }


    // ==========================================
    // 4. GET ATTEMPT DETAILS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public PublicQuizAttemptResponseDTO getAttempt(Long attemptId) {

        PublicQuizAttempt attempt =
                attemptRepository.findById(attemptId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Attempt not found"));

        return toAttemptResponse(attempt);
    }


    // ==========================================
    // 5. GET ALL ATTEMPTS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<PublicQuizAttemptResponseDTO> getAllAttempt(
            Long quizId) {

        return attemptRepository.findByQuizId(quizId)
                .stream()
                .map(this::toAttemptResponse)
                .toList();
    }


    // ==========================================
    // 6. GET ALL ATTEMPTS WITH PAGINATION
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public Page<PublicQuizAttemptResponseDTO> getAllAttempt(
            Long quizId,
            Pageable pageable) {

        return attemptRepository.findByQuizId(quizId, pageable)
                .map(this::toAttemptResponse);
    }


    // ==========================================
    // 7. GET PUBLIC QUIZ RESULT
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public PublicQuizResultResponseDTO getResult(Long attemptId) {

        PublicQuizAttempt attempt =
                attemptRepository.findById(attemptId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Attempt not found"));

        if (!attempt.isSubmitted()) {
            throw new BadRequestException(
                    "Quiz has not been submitted yet");
        }

        if (!Boolean.TRUE.equals(
                attempt.getQuiz().getShowResult())) {

            throw new BadRequestException(
                    "Result is not available yet");
        }

        List<PublicQuizAttemptAnswer> answers =
                answerRepository.findByAttemptId(attemptId);

        List<PublicQuizAnswerResultDTO> results =
                answers.stream()
                        .map(this::toAnswerResult)
                        .toList();

        return toResultResponse(attempt, results);
    }


    // ==========================================
    // 8. VALIDATE SELECTED OPTION INDEXES
    // ==========================================

    private void validateIndexes(
            Question question,
            List<Integer> indexes) {

        if (indexes == null) {
            throw new BadRequestException(
                    "Selected indexes cannot be null");
        }

        if (indexes.stream().anyMatch(
                index -> index == null ||
                        index < 0 ||
                        index >= question.getOptions().size())) {

            throw new BadRequestException("Invalid option index");
        }

        if (indexes.size() != new HashSet<>(indexes).size()) {
            throw new BadRequestException(
                    "Duplicate option indexes are not allowed");
        }
    }


    // ==========================================
    // 9. CUSTOM MAPPING METHODS
    // ==========================================

    private PublicQuizAttemptResponseDTO toAttemptResponse(
            PublicQuizAttempt attempt) {

        return PublicQuizAttemptResponseDTO.builder()
                .id(attempt.getId())
                .attemptId(attempt.getId())
                .quizId(attempt.getQuiz().getId())
                .name(attempt.getName())
                .totalQuestions(attempt.getTotalQuestions())
                .attemptedQuestions(attempt.getAttemptedQuestions())
                .startTime(attempt.getStartTime())
                .endTime(attempt.getEndTime())
                .submitted(attempt.isSubmitted())
                .build();
    }


    private PublicQuizAnswerResultDTO toAnswerResult(
            PublicQuizAttemptAnswer answer) {

        return PublicQuizAnswerResultDTO.builder()
                .questionId(answer.getQuestion().getId())
                .questionText(answer.getQuestion().getQuestion())
                .selectedIndexes(answer.getSelectedIndexes())
                .correctIndexes(answer.getCorrectIndexes())
                .correct(answer.isCorrect())
                .marksObtained(answer.getMarksObtained())
                .build();
    }


    private PublicQuizSubmitResponseDTO toSubmitResponse(
            PublicQuizAttempt attempt,
            List<PublicQuizAnswerResultDTO> results) {

        return PublicQuizSubmitResponseDTO.builder()
                .attemptId(attempt.getId())
                .quizId(attempt.getQuiz().getId())
                .name(attempt.getName())
                .answers(results)
                .showResult(true)
                .build();
    }


    private PublicQuizResultResponseDTO toResultResponse(
            PublicQuizAttempt attempt,
            List<PublicQuizAnswerResultDTO> results) {

        return PublicQuizResultResponseDTO.builder()
                .attemptId(attempt.getId())
                .quizId(attempt.getQuiz().getId())
                .name(attempt.getName())
                .answers(results)
                .score(attempt.getScore())
                .totalMarks(attempt.getTotalMarks())
                .percentage(attempt.getPercentage())
                .correctAnswers(attempt.getCorrectAnswers())
                .wrongAnswers(attempt.getWrongAnswers())
                .attemptedQuestions(attempt.getAttemptedQuestions())
                .status(attempt.getStatus())
                .build();
    }
}
