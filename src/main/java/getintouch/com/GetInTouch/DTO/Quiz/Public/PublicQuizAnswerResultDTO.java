package getintouch.com.GetInTouch.DTO.Quiz.Public;


import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicQuizAnswerResultDTO {

    private Long questionId;

    private String questionText;

    private List<String> options;

    private List<Integer> selectedIndexes;

    private List<Integer> correctIndexes;

    private boolean correct;

    private int marksObtained;
}
