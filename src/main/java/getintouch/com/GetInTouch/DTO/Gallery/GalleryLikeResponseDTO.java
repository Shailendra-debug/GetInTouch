package getintouch.com.GetInTouch.DTO.Gallery;


import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GalleryLikeResponseDTO {

    private Long galleryId;

    private Long totalLikes;

    private Boolean liked;
}
