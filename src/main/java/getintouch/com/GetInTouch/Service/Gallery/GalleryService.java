package getintouch.com.GetInTouch.Service.Gallery;

import getintouch.com.GetInTouch.DTO.Gallery.*;
import getintouch.com.GetInTouch.Entity.Gallery.GalleryType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GalleryService {

    // Gallery CRUD
    GalleryResponseDTO createGallery(
            GalleryRequestDTO request,
            Long userId
    );

    GalleryResponseDTO updateGallery(
            Long galleryId,
            GalleryRequestDTO request
    );

    void deleteGallery(Long galleryId);

    GalleryResponseDTO getGalleryById(
            Long galleryId,
            Long currentUserId
    );

    Page<GalleryResponseDTO> getAllGallery(
            Pageable pageable,
            Long currentUserId
    );

    Page<GalleryResponseDTO> getGalleryByType(
            GalleryType type,
            Pageable pageable,
            Long currentUserId
    );

    Page<GalleryResponseDTO> searchGallery(
            String title,
            Pageable pageable,
            Long currentUserId
    );

    // Like / Unlike
    GalleryLikeResponseDTO toggleLike(
            Long galleryId,
            Long userId
    );

    // Comments
    GalleryCommentResponseDTO addComment(
            Long galleryId,
            GalleryCommentRequestDTO request,
            Long userId
    );

    GalleryCommentResponseDTO updateComment(
            Long commentId,
            GalleryCommentRequestDTO request,
            Long userId
    );

    void deleteComment(
            Long commentId,
            Long userId
    );

    Page<GalleryCommentResponseDTO> getComments(
            Long galleryId,
            Pageable pageable
    );
}
