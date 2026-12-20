package getintouch.com.GetInTouch.Repository;

import getintouch.com.GetInTouch.Entity.Feedback.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // Get all active feedback with pagination
    Page<Feedback> findByActiveTrue(Pageable pageable);

    // Get active feedback ordered by admin display position
    Page<Feedback> findByActiveTrueOrderByDisplayOrderAscIdAsc(
            Pageable pageable
    );

    // Get all feedback ordered by display position (Admin)
    Page<Feedback> findAllByOrderByDisplayOrderAscIdAsc(Pageable pageable);


    // Get active feedback count
    long countByActiveTrue();

}
