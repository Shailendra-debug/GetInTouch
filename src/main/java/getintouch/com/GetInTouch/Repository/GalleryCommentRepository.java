package getintouch.com.GetInTouch.Repository;

import getintouch.com.GetInTouch.Entity.Gallery.GalleryComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GalleryCommentRepository
        extends JpaRepository<GalleryComment, Long> {

    Page<GalleryComment> findByGalleryIdAndActiveTrueOrderByCreatedAtDesc(
            Long galleryId,
            Pageable pageable
    );

    Page<GalleryComment> findByUserIdAndActiveTrue(
            Long userId,
            Pageable pageable
    );

    long countByGalleryIdAndActiveTrue(Long galleryId);

    long countByGalleryIdInAndActiveTrue(
            java.util.Collection<Long> galleryIds
    );

    boolean existsByIdAndUserIdAndActiveTrue(
            Long id,
            Long userId
    );
}
