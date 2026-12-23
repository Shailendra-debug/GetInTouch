package getintouch.com.GetInTouch.Controller.Public;

import getintouch.com.GetInTouch.DTO.Quiz.Public.*;
import getintouch.com.GetInTouch.DTO.Quiz.QuizResponseWithoutQuestionsDTO;
import getintouch.com.GetInTouch.Service.Quiz.Public.PublicQuizService;
import getintouch.com.GetInTouch.Service.Quiz.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/public/quiz")
@RequiredArgsConstructor
@Tag(
        name = "Public Quiz API",
        description = "Public APIs for active quizzes and guest quiz attempts. No authentication required."
)
public class PublicQuizController {

    private final QuizService quizService;
    private final PublicQuizService publicQuizService;


    // 1. Get All Active Quizzes
    @GetMapping
    @Operation(
            summary = "Get all active quizzes",
            description = "Retrieves all currently active quizzes without exposing quiz questions."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active quizzes retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<QuizResponseWithoutQuestionsDTO>>
    getAllActiveQuizzes() {

        return ResponseEntity.ok(
                quizService.getAllActiveQuizzes()
        );
    }


    // 2. Get Active Quiz By ID
    @GetMapping("/{id}")
    @Operation(
            summary = "Get active quiz by ID",
            description = "Retrieves the details of an active quiz using its unique ID. Questions are not included."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Quiz retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Quiz not found or inactive"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<QuizResponseWithoutQuestionsDTO> getActiveQuiz(

            @Parameter(
                    description = "Unique quiz ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long id) {

        return ResponseEntity.ok(
                quizService.getQuizSummary(id)
        );
    }


    // 3. Start Public Quiz
    @PostMapping("/start")
    @Operation(
            summary = "Start a public quiz",
            description = "Creates a new quiz attempt for a guest candidate. Candidate details and quiz ID are provided in the request body."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Quiz attempt created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Quiz not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<PublicQuizAttemptResponseDTO> startQuiz(

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Candidate details and quiz information required to start the quiz",
                    required = true
            )
            @Valid @RequestBody PublicQuizAttemptRequestDTO request) {

        PublicQuizAttemptResponseDTO response =
                publicQuizService.startQuiz(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // 4. Submit Public Quiz
    @PostMapping("/submit")
    @Operation(
            summary = "Submit public quiz",
            description = "Submits the candidate's quiz answers, evaluates responses and calculates the final score."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Quiz submitted successfully"),
            @ApiResponse(responseCode = "400", description = "Quiz already submitted or invalid request"),
            @ApiResponse(responseCode = "404", description = "Quiz attempt not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<PublicQuizSubmitResponseDTO> submitQuiz(

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Quiz attempt ID and candidate's submitted answers",
                    required = true
            )
            @Valid @RequestBody PublicQuizSubmitRequestDTO request) {

        PublicQuizSubmitResponseDTO response =
                publicQuizService.submitQuiz(request);

        return ResponseEntity.ok(response);
    }


    // 5. Get Quiz Attempt Details


}
