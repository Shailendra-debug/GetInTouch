package getintouch.com.GetInTouch.Entity.Quiz;

import getintouch.com.GetInTouch.Entity.Question.Question;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "public_quiz_attempt_answers",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"attempt_id", "question_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicQuizAttemptAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quiz Attempt Relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private PublicQuizAttempt attempt;

    // Question Relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // Selected Option Indexes
    @ElementCollection
    @CollectionTable(
            name = "attempt_selected_indexes",
            joinColumns = @JoinColumn(name = "answer_id")
    )
    @Column(name = "selected_index")
    @OrderColumn(name = "position")
    @Builder.Default
    private List<Integer> selectedIndexes = new ArrayList<>();

    // Correct Option Indexes
    @ElementCollection
    @CollectionTable(
            name = "attempt_correct_indexes",
            joinColumns = @JoinColumn(name = "answer_id")
    )
    @Column(name = "correct_index")
    @OrderColumn(name = "position")
    @Builder.Default
    private List<Integer> correctIndexes = new ArrayList<>();

    // Answer Evaluation
    @Column(nullable = false)
    private boolean correct;

    @Column(nullable = false)
    private int marksObtained;
}
