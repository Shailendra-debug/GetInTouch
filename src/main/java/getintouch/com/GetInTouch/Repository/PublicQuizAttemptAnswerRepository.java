package getintouch.com.GetInTouch.Repository;



import getintouch.com.GetInTouch.Entity.Quiz.PublicQuizAttemptAnswer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PublicQuizAttemptAnswerRepository
        extends JpaRepository<PublicQuizAttemptAnswer, Long> {

    // Find answers by Attempt ID
    List<PublicQuizAttemptAnswer> findByAttemptId(Long attemptId);

    // Find answers by Attempt ID with Pagination
    Page<PublicQuizAttemptAnswer> findByAttemptId(
            Long attemptId,
            Pageable pageable
    );

    // Find answer by Attempt ID and Question ID
    Optional<PublicQuizAttemptAnswer> findByAttemptIdAndQuestionId(
            Long attemptId,
            Long questionId
    );

    // Count answers by Attempt ID
    long countByAttemptId(Long attemptId);

    // Delete answers by Attempt ID
    void deleteByAttemptId(Long attemptId);

    // Check whether an answer exists
    boolean existsByAttemptIdAndQuestionId(
            Long attemptId,
            Long questionId
    );
}


