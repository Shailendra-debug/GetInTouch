package getintouch.com.GetInTouch.Service.Feedback;

import getintouch.com.GetInTouch.DTO.Feedback.FeedbackRequestDTO;
import getintouch.com.GetInTouch.DTO.Feedback.FeedbackResponseDTO;
import getintouch.com.GetInTouch.Entity.Feedback.Feedback;
import getintouch.com.GetInTouch.Entity.User.User;
import getintouch.com.GetInTouch.Repository.FeedbackRepository;
import getintouch.com.GetInTouch.Repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    // CREATE
    @Override
    public FeedbackResponseDTO createFeedback(
            FeedbackRequestDTO request) {



        Feedback feedback = new Feedback();

        feedback.setUserName(request.getUserName());
        feedback.setTitle(request.getTitle());
        feedback.setRating(request.getRating());
        feedback.setFeedbackText(request.getFeedbackText());
        feedback.setDisplayOrder(request.getDisplayOrder());
        feedback.setActive(request.getActive());
        feedback.setUserPhotoUrl(request.getUserPhotoUrl());

        return mapToDTO(feedbackRepository.save(feedback));
    }

    // GET ALL (ADMIN)
    @Override
    @Transactional(readOnly = true)
    public Page<FeedbackResponseDTO> getAllFeedback(
            Pageable pageable) {

        return feedbackRepository
                .findAllByOrderByDisplayOrderAscIdAsc(pageable)
                .map(this::mapToDTO);
    }

    // GET ACTIVE FEEDBACK (PUBLIC WEBSITE)
    @Override
    @Transactional(readOnly = true)
    public Page<FeedbackResponseDTO> getActiveFeedback(
            Pageable pageable) {

        return feedbackRepository
                .findByActiveTrueOrderByDisplayOrderAscIdAsc(pageable)
                .map(this::mapToDTO);
    }

    // GET BY ID
    @Override
    @Transactional(readOnly = true)
    public FeedbackResponseDTO getFeedbackById(Long id) {

        return mapToDTO(getFeedback(id));
    }

    // UPDATE
    @Override
    public FeedbackResponseDTO updateFeedback(
            Long id,
            FeedbackRequestDTO request) {

        Feedback feedback = getFeedback(id);

        feedback.setUserName(request.getUserName());
        feedback.setTitle(request.getTitle());
        feedback.setRating(request.getRating());
        feedback.setFeedbackText(request.getFeedbackText());
        feedback.setDisplayOrder(request.getDisplayOrder());
        feedback.setActive(request.getActive());
        feedback.setUserPhotoUrl(request.getUserPhotoUrl());

        return mapToDTO(feedbackRepository.save(feedback));
    }

    // UPDATE STATUS
    @Override
    public FeedbackResponseDTO updateFeedbackStatus(
            Long id,
            Boolean active) {

        if (active == null) {
            throw new IllegalArgumentException("Active status is required");
        }

        Feedback feedback = getFeedback(id);
        feedback.setActive(active);

        return mapToDTO(feedbackRepository.save(feedback));
    }

    // UPDATE DISPLAY POSITION
    @Override
    public FeedbackResponseDTO updateDisplayPosition(
            Long id,
            Integer displayOrder) {

        if (displayOrder == null || displayOrder < 1) {
            throw new IllegalArgumentException(
                    "Display order must be greater than 0");
        }

        Feedback feedback = getFeedback(id);
        feedback.setDisplayOrder(displayOrder);

        return mapToDTO(feedbackRepository.save(feedback));
    }

    // DELETE
    @Override
    public void deleteFeedback(Long id) {

        Feedback feedback = getFeedback(id);
        feedbackRepository.delete(feedback);
    }

    // FIND FEEDBACK
    private Feedback getFeedback(Long id) {

        return feedbackRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Feedback not found with id: " + id));
    }

    // ENTITY TO DTO
    private FeedbackResponseDTO mapToDTO(Feedback feedback) {


        return FeedbackResponseDTO.builder()
                .id(feedback.getId())
                .userName(feedback.getUserName())
                .userPhoto(feedback.getUserPhotoUrl())
                .title(feedback.getTitle())
                .rating(feedback.getRating())
                .feedbackText(feedback.getFeedbackText())
                .displayOrder(feedback.getDisplayOrder())
                .active(feedback.getActive())
                .createdAt(feedback.getCreatedAt())
                .updatedAt(feedback.getUpdatedAt())
                .build();
    }
}
