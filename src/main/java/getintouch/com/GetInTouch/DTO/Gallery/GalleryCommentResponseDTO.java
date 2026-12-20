package getintouch.com.GetInTouch.DTO.Gallery;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GalleryCommentResponseDTO {

    private Long id;

    private Long galleryId;

    private Long userId;

    private String userName;

    private String comment;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
