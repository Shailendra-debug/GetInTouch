package getintouch.com.GetInTouch.DTO.Feedback;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponseDTO {

    private Long id;

    private String userName;

    private String userPhoto;

    private String title;

    private Integer rating;

    private String feedbackText;

    private Integer displayOrder;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
