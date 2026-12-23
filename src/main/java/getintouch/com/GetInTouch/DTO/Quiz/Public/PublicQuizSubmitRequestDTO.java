package getintouch.com.GetInTouch.DTO.Quiz.Public;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicQuizSubmitRequestDTO {

    @NotNull
    private Long attemptId;

    @NotEmpty
    @Valid
    private List<PublicQuizAnswerDTO> answers;
}
