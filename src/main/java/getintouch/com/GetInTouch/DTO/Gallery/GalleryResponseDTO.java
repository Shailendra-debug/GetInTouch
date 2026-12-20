package getintouch.com.GetInTouch.DTO.Gallery;

import getintouch.com.GetInTouch.Entity.Gallery.GalleryType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GalleryResponseDTO {

    private Long id;

    private String title;

    private String description;

    private GalleryType type;

    private String mediaUrl;

    private String thumbnailUrl;

    private Long userId;

    private String userName;

    private Long totalLikes;

    private Long totalComments;

    private Boolean likedByCurrentUser;

    private LocalDateTime createdAt;
}
