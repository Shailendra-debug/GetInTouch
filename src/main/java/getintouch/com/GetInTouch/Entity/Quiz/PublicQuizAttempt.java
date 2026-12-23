package getintouch.com.GetInTouch.Entity.Quiz;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "public_quiz_attempts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicQuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quiz Relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    // Candidate Information
    @NotNull
    @Column(nullable = false)
    private String name;

    private String phone;

    private String email;

    // Question Statistics
    private int totalQuestions;

    private int attemptedQuestions;

    private int correctAnswers;

    private int wrongAnswers;

    // Result Information
    private int score;

    private int totalMarks;

    private double percentage;

    @Enumerated(EnumType.STRING)
    private ResultStatus status;

    // Time Information
    private OffsetDateTime startTime;

    private OffsetDateTime endTime;

    // Submission Status
    private boolean submitted;
}


