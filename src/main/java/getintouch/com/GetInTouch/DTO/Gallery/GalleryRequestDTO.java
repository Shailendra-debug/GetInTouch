package getintouch.com.GetInTouch.DTO.Gallery;

import getintouch.com.GetInTouch.Entity.Gallery.GalleryType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GalleryRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @Size(max = 1000)
    private String description;

    @NotNull(message = "Gallery type is required")
    private GalleryType type;

    @NotBlank(message = "Media URL is required")
    @Size(max = 1000)
    private String mediaUrl;

    @Size(max = 1000)
    private String thumbnailUrl;
}
