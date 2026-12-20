package getintouch.com.GetInTouch.DTO.Note;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotesRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @NotNull(message = "Main price is required")
    @DecimalMin(value = "0.0", message = "Main price cannot be negative")
    private BigDecimal mainPrice;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", message = "Price cannot be negative")
    private BigDecimal price;

    private String description;

    private String thumbnailUrl;

    @NotBlank(message = "PDF URL is required")
    private String pdfUrl;

    private String demoNotesUrl;

    @NotNull(message = "Paper ID is required")
    private Long paperId;

    @Builder.Default
    private Boolean isPaid = false;

    @Builder.Default
    private Boolean active = true;
}