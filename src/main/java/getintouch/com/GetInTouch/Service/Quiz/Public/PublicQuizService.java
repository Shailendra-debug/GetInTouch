package getintouch.com.GetInTouch.Service.Quiz.Public;


import getintouch.com.GetInTouch.DTO.Quiz.Public.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PublicQuizService {

    // Start Public Quiz
    PublicQuizAttemptResponseDTO startQuiz(
            PublicQuizAttemptRequestDTO request
    );

    // Submit Individual Answer
    void saveAnswer(
            Long attemptId,
            SubmitPublicQuizAnswerRequestDTO request
    );

    // Submit Complete Quiz
    PublicQuizSubmitResponseDTO submitQuiz(
            PublicQuizSubmitRequestDTO request
    );

    // Get Attempt Details
    PublicQuizAttemptResponseDTO getAttempt(
            Long attemptId
    );


    List<PublicQuizAttemptResponseDTO> getAllAttempt(
            Long quizId
    );

    Page<PublicQuizAttemptResponseDTO> getAllAttempt(
            Long quizId,
            Pageable pageable
    );

    // Get Quiz Result
    PublicQuizResultResponseDTO getResult(
            Long attemptId
    );
}
