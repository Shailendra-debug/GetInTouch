package getintouch.com.GetInTouch.Controller;

import getintouch.com.GetInTouch.DTO.Question.QuestionCreateRequestDto;
import getintouch.com.GetInTouch.DTO.Question.QuestionResponseDto;
import getintouch.com.GetInTouch.DTO.Question.QuestionUpdateRequestDto;
import getintouch.com.GetInTouch.Entity.Quiz.Course;
import getintouch.com.GetInTouch.Service.File.FileUploadService;
import getintouch.com.GetInTouch.Service.Question.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@Tag(name = "Question Management", description = "Endpoints for creating, managing, and randomly generating quiz questions")

@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Success"),
        @ApiResponse(responseCode = "201", description = "Created"),
        @ApiResponse(responseCode = "400", description = "Bad Request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden"),
        @ApiResponse(responseCode = "404", description = "Resource Not Found"),
        @ApiResponse(responseCode = "500", description = "Internal Server Error")
})

public class QuestionController {

    private final QuestionService questionService;
    private final FileUploadService uploadService;

    // =========================================================================
    // WRITE OPERATIONS (Admins Only)
    // =========================================================================

    @Operation(summary = "Create a question", description = "Adds a new question to a specific active chapter.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Question created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error (e.g., empty options, out-of-bounds correct index)")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<QuestionResponseDto> createQuestion(@RequestBody QuestionCreateRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(questionService.create(request));
    }

    @Operation(summary = "Update a question", description = "Modifies question text, options, correct answers, or moves it to a new chapter.")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<QuestionResponseDto> updateQuestion(@PathVariable Long id, @RequestBody QuestionUpdateRequestDto request) {
        return ResponseEntity.ok(questionService.update(id, request));
    }

    @Operation(summary = "Soft delete a question", description = "Deactivates a question so it no longer appears in quizzes.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // READ OPERATIONS (Users & Admins)
    // =========================================================================

    @Operation(
            summary = "Get all questions",
            description = "Retrieves all active questions across all chapters with pagination."
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping
    public ResponseEntity<Page<QuestionResponseDto>> getAllQuestions(
            Pageable pageable) {

        return ResponseEntity.ok(questionService.getAllActiveQuestions(pageable));
    }




    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(
            summary = "Get all active questions",
            description = "Returns all active questions with pagination."
    )
    public ResponseEntity<Page<QuestionResponseDto>> getAllActiveQuestions(
            Pageable pageable) {

        return ResponseEntity.ok(
                questionService.getAllActiveQuestions(pageable)
        );
    }

    @GetMapping("/inactive")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get all inactive questions",
            description = "Returns all deactivated questions with pagination."
    )
    public ResponseEntity<Page<QuestionResponseDto>> getAllInactiveQuestions(
            Pageable pageable) {

        return ResponseEntity.ok(
                questionService.getAllInactiveQuestions(pageable)
        );
    }


    @Operation(summary = "Get question by ID", description = "Fetches a single active question completely with its options and answers.")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<QuestionResponseDto> getQuestionById(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.getById(id));
    }

    // =========================================================================
    // ADVANCED FETCHING (Users & Admins)
    // =========================================================================

    @Operation(
            summary = "Get questions by Chapter",
            description = "Retrieves all active questions for a specific chapter with pagination."
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/chapter/{chapterId}")
    public ResponseEntity<Page<QuestionResponseDto>> getQuestionsByChapter(
            @PathVariable Long chapterId,
            Pageable pageable) {

        return ResponseEntity.ok(
                questionService.getByChapterId(chapterId, pageable)
        );
    }


    @Operation(
            summary = "Get questions by Multiple Chapters",
            description = "Retrieves questions for all chapters associated with a paper ID with pagination."
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/course")
    public ResponseEntity<Page<QuestionResponseDto>> getQuestionsByMultipleChapters(
            @Parameter(description = "Paper ID")
            @RequestParam Long paperId,
            Pageable pageable) {

        return ResponseEntity.ok(
                questionService.getByMultipleChapters(paperId, pageable)
        );
    }

    @Operation(
            summary = "Search questions",
            description = "Searches question text across the database with pagination."
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<Page<QuestionResponseDto>> searchQuestions(
            @RequestParam String keyword,
            Pageable pageable) {

        return ResponseEntity.ok(
                questionService.searchByKeyword(keyword, pageable)
        );
    }

    @Operation(summary = "Generate Random Quiz", description = "Highly optimized endpoint to grab a random subset of questions for a test.")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/random")
    public ResponseEntity<List<QuestionResponseDto>> getRandomQuiz(
            @Parameter(description = "The target Chapter ID") @RequestParam Long chapterId,
            @Parameter(description = "Number of questions to return (defaults to 10)") @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(questionService.generateRandomQuiz(chapterId, limit));
    }

    @Operation(summary = "Count questions in Chapter", description = "Returns the total number of active questions in a given chapter.")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/chapter/{chapterId}/count")
    public ResponseEntity<Long> getChapterQuestionCount(@PathVariable Long chapterId) {
        return ResponseEntity.ok(questionService.countByChapter(chapterId));
    }

    // =========================================================================
    // ADMIN / TRASH BIN MANAGEMENT (Admins Only)
    // =========================================================================

    @Operation(summary = "View Trash Bin by Chapter", description = "Fetches all deactivated (soft-deleted) questions for a chapter.")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/chapter/{chapterId}/trash")
    public ResponseEntity<List<QuestionResponseDto>> getDeactivatedQuestions(@PathVariable Long chapterId) {
        return ResponseEntity.ok(questionService.getDeactivatedQuestionsByChapter(chapterId));
    }

    @Operation(summary = "Reactivate Question", description = "Restores a soft-deleted question.")
    @PreAuthorize("hasRole('ADMIN')")
        @PutMapping("/{id}/activate")
    public ResponseEntity<Void> activateQuestion(@PathVariable Long id) {
        questionService.activate(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Deactivate Question", description = "Soft-deletes an active question.")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateQuestion(@PathVariable Long id) {
        questionService.deactivate(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Permanently Delete Question", description = "DANGER: Hard deletes the question from the database forever.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/hard")
    public ResponseEntity<Void> hardDeleteQuestion(@PathVariable Long id) {
        questionService.hardDelete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Create Multiple Questions",
            description = "Create multiple questions in a single request (ADMIN only)"
    )
    @PostMapping("/bulk")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<QuestionResponseDto>> createQuestions(
            @RequestBody @Valid List<QuestionCreateRequestDto> request) {

        List<QuestionResponseDto> response =
                questionService.createListOfQus(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Upload Image",
            description = "Upload an image file and return its URL"
    )
    @PostMapping("/img")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createSlider(
            @RequestParam MultipartFile file) {
        String url=uploadService.uploadFile(file,"paper");
        return ResponseEntity.ok(url);
    }
}