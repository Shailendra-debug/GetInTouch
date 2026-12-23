package getintouch.com.GetInTouch.Repository;



import getintouch.com.GetInTouch.Entity.Quiz.PublicQuizAttempt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PublicQuizAttemptRepository
        extends JpaRepository<PublicQuizAttempt, Long> {

    // Find attempts by Quiz ID
    List<PublicQuizAttempt> findByQuizId(Long quizId);

    // Find attempts by Quiz ID with Pagination
    Page<PublicQuizAttempt> findByQuizId(
            Long quizId,
            Pageable pageable
    );

    // Find attempts by Phone
    List<PublicQuizAttempt> findByPhone(String phone);

    // Find attempts by Phone with Pagination
    Page<PublicQuizAttempt> findByPhone(
            String phone,
            Pageable pageable
    );

    // Find attempts by Email
    List<PublicQuizAttempt> findByEmail(String email);

    // Find attempts by Email with Pagination
    Page<PublicQuizAttempt> findByEmail(
            String email,
            Pageable pageable
    );

    // Find submitted attempts
    List<PublicQuizAttempt> findBySubmittedTrue();

    // Find submitted attempts with Pagination
    Page<PublicQuizAttempt> findBySubmittedTrue(
            Pageable pageable
    );

    // Find attempts by Quiz ID and Submission Status
    List<PublicQuizAttempt> findByQuizIdAndSubmitted(
            Long quizId,
            boolean submitted
    );

    // Find attempts by Quiz ID and Submission Status with Pagination
    Page<PublicQuizAttempt> findByQuizIdAndSubmitted(
            Long quizId,
            boolean submitted,
            Pageable pageable
    );

    // Count attempts by Quiz ID
    long countByQuizId(Long quizId);
}


