package getintouch.com.GetInTouch.Repository;

import getintouch.com.GetInTouch.Entity.Gallery.GalleryLike;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GalleryLikeRepository
        extends JpaRepository<GalleryLike, Long> {

    boolean existsByGalleryIdAndUserId(Long galleryId, Long userId);

    long countByGalleryId(Long galleryId);

    void deleteByGalleryIdAndUserId(Long galleryId, Long userId);

    long countByGalleryIdIn(
            java.util.Collection<Long> galleryIds
    );
}