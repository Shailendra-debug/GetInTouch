package getintouch.com.GetInTouch.Controller.Public;


import getintouch.com.GetInTouch.DTO.Feedback.FeedbackResponseDTO;
import getintouch.com.GetInTouch.Service.Feedback.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/feedback")
@RequiredArgsConstructor
@Tag(name = "Feedback Management", description = "General feedback APIs")

public class PublicFeedbackController {

    private final FeedbackService feedbackService;

    @Operation(summary = "Get active feedback",
            description = "Retrieve active feedback for website display")
    @GetMapping
    public ResponseEntity<Page<FeedbackResponseDTO>> getActiveFeedback(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                feedbackService.getActiveFeedback(pageable));
    }

    @Operation(summary = "Get feedback by ID")
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponseDTO> getFeedbackById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                feedbackService.getFeedbackById(id));
    }
}
