package getintouch.com.GetInTouch.DTO.Quiz.Public;


import jakarta.validation.constraints.NotNull;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicQuizAnswerRequestDTO {

    @NotNull(message = "Question ID is required")
    private Long questionId;

    @NotNull(message = "Selected indexes are required")
    private List<Integer> selectedIndexes;
}

