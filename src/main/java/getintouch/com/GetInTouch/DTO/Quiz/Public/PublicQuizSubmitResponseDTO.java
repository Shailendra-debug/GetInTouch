package getintouch.com.GetInTouch.DTO.Quiz.Public;


import getintouch.com.GetInTouch.Entity.Quiz.ResultStatus;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicQuizSubmitResponseDTO {

    private Long attemptId;

    private Long quizId;

    private String name;

    private boolean showResult;

    private String message;

    private int totalQuestions;

    private int attemptedQuestions;

    private int correctAnswers;

    private int wrongAnswers;

    private int score;

    private int totalMarks;

    private double percentage;

    private ResultStatus status;

    private List<PublicQuizAnswerResultDTO> answers;
}

