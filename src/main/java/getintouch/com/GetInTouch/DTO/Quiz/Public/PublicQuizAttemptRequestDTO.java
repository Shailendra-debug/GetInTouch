package getintouch.com.GetInTouch.DTO.Quiz.Public;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicQuizAttemptRequestDTO {

    @NotNull(message = "Quiz ID is required")
    private Long quizId;

    @NotBlank(message = "Name is required")
    @Size(max = 100)
    private String name;

    @Size(max = 15)
    private String phone;

    @Email(message = "Invalid email address")
    @Size(max = 150)
    private String email;
}

