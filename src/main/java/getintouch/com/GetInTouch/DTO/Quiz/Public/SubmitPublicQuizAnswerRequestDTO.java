package getintouch.com.GetInTouch.DTO.Quiz.Public;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmitPublicQuizAnswerRequestDTO {

    @NotNull(message = "Question ID is required")
    private Long questionId;

    private List<Integer> selectedIndexes;
}
