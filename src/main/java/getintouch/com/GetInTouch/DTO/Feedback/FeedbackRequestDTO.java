package getintouch.com.GetInTouch.DTO.Feedback;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeedbackRequestDTO {

    @NotNull(message = "User Name is required")
    private String userName;

    @NotNull(message = "User Photo Url is required")
    private String userPhotoUrl;

    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Minimum rating is 1")
    @Max(value = 5, message = "Maximum rating is 5")
    private Integer rating;

    @NotBlank(message = "Feedback text is required")
    @Size(max = 2000)
    private String feedbackText;

    @NotNull(message = "Display order is required")
    @Min(value = 1)
    private Integer displayOrder;

    @NotNull(message = "Active status is required")
    private Boolean active;
}
