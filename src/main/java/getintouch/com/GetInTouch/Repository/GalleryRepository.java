package getintouch.com.GetInTouch.Repository;

import getintouch.com.GetInTouch.Entity.Gallery.Gallery;
import getintouch.com.GetInTouch.Entity.Gallery.GalleryType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GalleryRepository extends JpaRepository<Gallery, Long> {

    Page<Gallery> findByActiveTrue(Pageable pageable);

    Page<Gallery> findByActiveTrueAndType(
            GalleryType type,
            Pageable pageable
    );

    Optional<Gallery> findByIdAndActiveTrue(Long id);

    Page<Gallery> findByUserIdAndActiveTrue(
            Long userId,
            Pageable pageable
    );

    Page<Gallery> findByActiveTrueAndTitleContainingIgnoreCase(
            String title,
            Pageable pageable
    );

    boolean existsByIdAndActiveTrue(Long id);
}
