package getintouch.com.GetInTouch.DTO.Quiz.Public;


import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicQuizAttemptResponseDTO {

    private Long id;

    private Long attemptId;

    private Long quizId;

    private String name;

    private int totalQuestions;

    private int attemptedQuestions;

    private OffsetDateTime startTime;

    private OffsetDateTime endTime;

    private boolean submitted;
}

