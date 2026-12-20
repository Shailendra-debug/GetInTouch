package getintouch.com.GetInTouch.Controller;

import getintouch.com.GetInTouch.DTO.Feedback.FeedbackRequestDTO;
import getintouch.com.GetInTouch.DTO.Feedback.FeedbackResponseDTO;
import getintouch.com.GetInTouch.Service.Feedback.FeedbackService;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@Tag(name = "Feedback Management", description = "General feedback APIs")
public class FeedbackController {

    private final FeedbackService feedbackService;

    // CREATE FEEDBACK
    @Operation(summary = "Create feedback",
            description = "Admin can create feedback for a user")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Feedback created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<FeedbackResponseDTO> createFeedback(
            @Valid @RequestBody FeedbackRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.createFeedback(request));
    }

    // GET ALL FEEDBACK (ADMIN)
    @Operation(summary = "Get all feedback",
            description = "Admin can retrieve all feedback with pagination")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public ResponseEntity<Page<FeedbackResponseDTO>> getAllFeedback(
            @Parameter(description = "Page number, starting from 0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of records per page")
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(
                page, size,
                Sort.by("displayOrder").ascending()
                        .and(Sort.by("id").ascending()));

        return ResponseEntity.ok(
                feedbackService.getAllFeedback(pageable));
    }

    // GET ACTIVE FEEDBACK (PUBLIC)
    @Operation(summary = "Get active feedback",
            description = "Retrieve active feedback for website display")
    @GetMapping("/public")
    public ResponseEntity<Page<FeedbackResponseDTO>> getActiveFeedback(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                feedbackService.getActiveFeedback(pageable));
    }

    // GET FEEDBACK BY ID
    @Operation(summary = "Get feedback by ID",
            description = "Admin can retrieve feedback details")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponseDTO> getFeedbackById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                feedbackService.getFeedbackById(id));
    }

    // UPDATE FEEDBACK
    @Operation(summary = "Update feedback",
            description = "Admin can update feedback details")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponseDTO> updateFeedback(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackRequestDTO request) {

        return ResponseEntity.ok(
                feedbackService.updateFeedback(id, request));
    }

    // UPDATE STATUS
    @Operation(summary = "Update feedback status",
            description = "Admin can activate or deactivate feedback")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<FeedbackResponseDTO> updateFeedbackStatus(
            @PathVariable Long id,
            @RequestParam Boolean active) {

        return ResponseEntity.ok(
                feedbackService.updateFeedbackStatus(id, active));
    }

    // UPDATE DISPLAY POSITION
    @Operation(summary = "Update feedback display position",
            description = "Admin can change feedback display order")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/position")
    public ResponseEntity<FeedbackResponseDTO> updateDisplayPosition(
            @PathVariable Long id,
            @RequestParam Integer displayOrder) {

        return ResponseEntity.ok(
                feedbackService.updateDisplayPosition(id, displayOrder));
    }

    // DELETE FEEDBACK
    @Operation(summary = "Delete feedback",
            description = "Admin can permanently delete feedback")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(
            @PathVariable Long id) {

        feedbackService.deleteFeedback(id);

        return ResponseEntity.noContent().build();
    }
}