package getintouch.com.GetInTouch.Controller;

import getintouch.com.GetInTouch.DTO.Quiz.Public.PublicQuizAttemptResponseDTO;
import getintouch.com.GetInTouch.DTO.Quiz.QuizSubmitByQuizIdDtu;
import getintouch.com.GetInTouch.DTO.Quiz.QuizSubmitRequestDto;
import getintouch.com.GetInTouch.DTO.Quiz.QuizSubmitResponseDto;
import getintouch.com.GetInTouch.Service.Quiz.Public.PublicQuizService;
import getintouch.com.GetInTouch.Service.Quiz.QuizAttemptService;
import getintouch.com.GetInTouch.security.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mapstruct.ap.shaded.freemarker.ext.beans._BeansAPI;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Tag(name = "Quiz Attempt APIs", description = "Submit quiz and view results")
@RestController
@RequestMapping("/api/quiz-attempts")
@RequiredArgsConstructor
public class QuizAttemptController {

    private final QuizAttemptService service;
    private final PublicQuizService publicQuizService;

    /* =====================================================
       SUBMIT QUIZ (USER)
       ===================================================== */
    @Operation(summary = "Submit Quiz", description = "Submit quiz answers and get result (USER only)")
    @ApiResponse(responseCode = "200", description = "Quiz submitted successfully")
    @ApiResponse(responseCode = "403", description = "Forbidden - Only USER allowed")
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/submit")
    public ResponseEntity<QuizSubmitResponseDto> submit(
            @Valid @RequestBody QuizSubmitRequestDto dto) {

        return ResponseEntity.ok(service.submitQuiz(dto));
    }

    /* =====================================================
       GET ATTEMPT BY ID
       ===================================================== */
    @Operation(summary = "Get Quiz Attempt By ID", description = "Fetch quiz attempt details by ID")
    @ApiResponse(responseCode = "200", description = "Attempt found")
    @ApiResponse(responseCode = "404", description = "Attempt not found")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{attemptId}")
    public ResponseEntity<QuizSubmitResponseDto> getById(
            @PathVariable Long attemptId) {

        return ResponseEntity.ok(service.getByAttemptId(attemptId));
    }

    /* =====================================================
       GET ALL ATTEMPTS OF CURRENT USER
       ===================================================== */
    @Operation(summary = "Get User Quiz Attempts", description = "Fetch all quiz attempts of logged-in user")
    @ApiResponse(responseCode = "200", description = "Attempts fetched successfully")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/user")
    public ResponseEntity<List<QuizSubmitResponseDto>> getAllByUser() {

        Long userId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(service.getAllByUserId(userId));
    }


    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(
            summary = "Get all submitted quiz attempts",
            description = "Fetch all submitted attempts of a quiz for admin."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Quiz attempts fetched successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Quiz not found"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied. Admin role required"
            )
    })
    @GetMapping("/quiz/{id}")
    public ResponseEntity<List<QuizSubmitByQuizIdDtu>>
    getAllSubmitQuizForAdmin(
            @Parameter(description = "Quiz ID", example = "1")
            @PathVariable long id) {

        List<QuizSubmitByQuizIdDtu> list = service.getAllByQuizId(id);

        if (list == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(list);
    }


    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(
            summary = "Get quiz attempts with pagination",
            description = "Fetch quiz attempts for admin with pagination and sorting support."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Paginated quiz attempts fetched successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Quiz not found"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied. Admin role required"
            )
    })


    @GetMapping("/{quizId}/attempts")
    public ResponseEntity<Page<QuizSubmitByQuizIdDtu>> getAllByQuizId(

            @Parameter(
                    description = "Quiz ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long quizId,
            @ParameterObject
            @PageableDefault(
                    page = 0,
                    size = 100,
                    sort = "id",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                service.getAllByQuizId(quizId, pageable)
        );
    }

    // 6. Get All Attempts Without Pagination
    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/{quizId}/public/attempts/all")
    @Operation(
            summary = "Get all quiz attempts For Admin",
            description = "Returns all attempts submitted or created for a particular quiz."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Attempts retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    public ResponseEntity<List<PublicQuizAttemptResponseDTO>> getAllAttempts(

            @Parameter(description = "Quiz ID", example = "10")
            @PathVariable Long quizId) {

        return ResponseEntity.ok(
                publicQuizService.getAllAttempt(quizId)
        );
    }


    // 7. Get All Attempts With Pagination
    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/{quizId}/public/attempts")
    @Operation(
            summary = "Get paginated quiz attempts For Admin",
            description = "Returns quiz attempts page by page."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paginated attempts retrieved"),
            @ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    public ResponseEntity<Page<PublicQuizAttemptResponseDTO>> getAllAttempts(

            @Parameter(description = "Quiz ID", example = "10")
            @PathVariable Long quizId,

            @PageableDefault(
                    page = 0,
                    size = 100,
                    sort = "id",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                publicQuizService.getAllAttempt(quizId, pageable)
        );
    }
}
