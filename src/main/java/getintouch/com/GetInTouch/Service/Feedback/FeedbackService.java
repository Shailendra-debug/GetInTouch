package getintouch.com.GetInTouch.Service.Feedback;

import getintouch.com.GetInTouch.DTO.Feedback.FeedbackRequestDTO;
import getintouch.com.GetInTouch.DTO.Feedback.FeedbackResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FeedbackService {

    FeedbackResponseDTO createFeedback(FeedbackRequestDTO request);

    Page<FeedbackResponseDTO> getAllFeedback(Pageable pageable);

    Page<FeedbackResponseDTO> getActiveFeedback(Pageable pageable);

    FeedbackResponseDTO getFeedbackById(Long id);

    FeedbackResponseDTO updateFeedback(
            Long id,
            FeedbackRequestDTO request
    );

    FeedbackResponseDTO updateFeedbackStatus(
            Long id,
            Boolean active
    );

    FeedbackResponseDTO updateDisplayPosition(
            Long id,
            Integer displayOrder
    );

    void deleteFeedback(Long id);
}
