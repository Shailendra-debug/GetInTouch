package getintouch.com.GetInTouch.DTO.Quiz.Public;


import getintouch.com.GetInTouch.Entity.Quiz.ResultStatus;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicQuizResultResponseDTO {

    private Long attemptId;

    private Long quizId;

    private String name;

    private int totalQuestions;

    private int attemptedQuestions;

    private int correctAnswers;

    private int wrongAnswers;

    private int score;

    private int totalMarks;

    private double percentage;

    private ResultStatus status;

    private OffsetDateTime startTime;

    private OffsetDateTime endTime;

    private List<PublicQuizAnswerResultDTO> answers;
}

