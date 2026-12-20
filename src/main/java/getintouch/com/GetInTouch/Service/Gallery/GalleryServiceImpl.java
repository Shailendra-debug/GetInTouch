package getintouch.com.GetInTouch.Service.Gallery;


import getintouch.com.GetInTouch.DTO.Gallery.*;
import getintouch.com.GetInTouch.Entity.Gallery.Gallery;
import getintouch.com.GetInTouch.Entity.Gallery.GalleryComment;
import getintouch.com.GetInTouch.Entity.Gallery.GalleryLike;
import getintouch.com.GetInTouch.Entity.Gallery.GalleryType;
import getintouch.com.GetInTouch.Entity.User.User;
import getintouch.com.GetInTouch.Repository.GalleryCommentRepository;
import getintouch.com.GetInTouch.Repository.GalleryLikeRepository;
import getintouch.com.GetInTouch.Repository.GalleryRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class GalleryServiceImpl implements GalleryService {

    private final GalleryRepository galleryRepository;
    private final GalleryLikeRepository galleryLikeRepository;
    private final GalleryCommentRepository galleryCommentRepository;
    private final EntityManager entityManager;

    // ================= CREATE GALLERY =================

    @Override
    public GalleryResponseDTO createGallery(
            GalleryRequestDTO request,
            Long userId) {

        User user = entityManager.getReference(User.class, userId);

        Gallery gallery = Gallery.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType())
                .mediaUrl(request.getMediaUrl())
                .thumbnailUrl(request.getThumbnailUrl())
                .user(user)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        Gallery saved = galleryRepository.save(gallery);

        return mapGallery(saved, userId);
    }

    // ================= UPDATE GALLERY =================

    @Override
    public GalleryResponseDTO updateGallery(
            Long galleryId,
            GalleryRequestDTO request) {

        Gallery gallery = getActiveGallery(galleryId);

        gallery.setTitle(request.getTitle());
        gallery.setDescription(request.getDescription());
        gallery.setType(request.getType());
        gallery.setMediaUrl(request.getMediaUrl());
        gallery.setThumbnailUrl(request.getThumbnailUrl());
        gallery.setUpdatedAt(LocalDateTime.now());

        Gallery updated = galleryRepository.save(gallery);

        return mapGallery(updated, null);
    }

    // ================= DELETE GALLERY =================

    @Override
    public void deleteGallery(Long galleryId) {

        Gallery gallery = getActiveGallery(galleryId);

        gallery.setActive(false);
        gallery.setUpdatedAt(LocalDateTime.now());

        galleryRepository.save(gallery);
    }

    // ================= GET GALLERY BY ID =================

    @Override
    @Transactional(readOnly = true)
    public GalleryResponseDTO getGalleryById(
            Long galleryId,
            Long currentUserId) {

        Gallery gallery = getActiveGallery(galleryId);

        return mapGallery(gallery, currentUserId);
    }

    // ================= GET ALL GALLERY =================

    @Override
    @Transactional(readOnly = true)
    public Page<GalleryResponseDTO> getAllGallery(
            Pageable pageable,
            Long currentUserId) {

        return galleryRepository.findByActiveTrue(pageable)
                .map(gallery -> mapGallery(gallery, currentUserId));
    }

    // ================= GET BY TYPE =================

    @Override
    @Transactional(readOnly = true)
    public Page<GalleryResponseDTO> getGalleryByType(
            GalleryType type,
            Pageable pageable,
            Long currentUserId) {

        return galleryRepository
                .findByActiveTrueAndType(type, pageable)
                .map(gallery -> mapGallery(gallery, currentUserId));
    }

    // ================= SEARCH GALLERY =================

    @Override
    @Transactional(readOnly = true)
    public Page<GalleryResponseDTO> searchGallery(
            String title,
            Pageable pageable,
            Long currentUserId) {

        return galleryRepository
                .findByActiveTrueAndTitleContainingIgnoreCase(
                        title, pageable)
                .map(gallery -> mapGallery(gallery, currentUserId));
    }

    // ================= LIKE / UNLIKE =================

    @Override
    public GalleryLikeResponseDTO toggleLike(
            Long galleryId,
            Long userId) {

        Gallery gallery = getActiveGallery(galleryId);

        boolean liked = galleryLikeRepository
                .existsByGalleryIdAndUserId(galleryId, userId);

        if (liked) {
            galleryLikeRepository
                    .deleteByGalleryIdAndUserId(galleryId, userId);
        } else {
            User user = entityManager.getReference(User.class, userId);

            GalleryLike like = GalleryLike.builder()
                    .gallery(gallery)
                    .user(user)
                    .createdAt(LocalDateTime.now())
                    .build();

            galleryLikeRepository.save(like);
        }

        boolean currentStatus = !liked;

        long totalLikes = galleryLikeRepository
                .countByGalleryId(galleryId);

        return GalleryLikeResponseDTO.builder()
                .galleryId(galleryId)
                .totalLikes(totalLikes)
                .liked(currentStatus)
                .build();
    }

    // ================= ADD COMMENT =================

    @Override
    public GalleryCommentResponseDTO addComment(
            Long galleryId,
            GalleryCommentRequestDTO request,
            Long userId) {

        Gallery gallery = getActiveGallery(galleryId);

        User user = entityManager.getReference(User.class, userId);

        GalleryComment comment = GalleryComment.builder()
                .gallery(gallery)
                .user(user)
                .comment(request.getComment())
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        GalleryComment saved =
                galleryCommentRepository.save(comment);

        return mapComment(saved);
    }

    // ================= UPDATE COMMENT =================

    @Override
    public GalleryCommentResponseDTO updateComment(
            Long commentId,
            GalleryCommentRequestDTO request,
            Long userId) {

        GalleryComment comment = galleryCommentRepository
                .findById(commentId)
                .filter(c -> Boolean.TRUE.equals(c.getActive()))
                .orElseThrow(() ->
                        new RuntimeException("Comment not found"));

        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException(
                    "You are not allowed to update this comment");
        }

        comment.setComment(request.getComment());
        comment.setUpdatedAt(LocalDateTime.now());

        GalleryComment updated =
                galleryCommentRepository.save(comment);

        return mapComment(updated);
    }

    // ================= DELETE COMMENT =================

    @Override
    public void deleteComment(Long commentId, Long userId) {

        GalleryComment comment = galleryCommentRepository
                .findById(commentId)
                .filter(c -> Boolean.TRUE.equals(c.getActive()))
                .orElseThrow(() ->
                        new RuntimeException("Comment not found"));

        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException(
                    "You are not allowed to delete this comment");
        }

        comment.setActive(false);
        comment.setUpdatedAt(LocalDateTime.now());

        galleryCommentRepository.save(comment);
    }

    // ================= GET COMMENTS =================

    @Override
    @Transactional(readOnly = true)
    public Page<GalleryCommentResponseDTO> getComments(
            Long galleryId,
            Pageable pageable) {

        getActiveGallery(galleryId);

        return galleryCommentRepository
                .findByGalleryIdAndActiveTrueOrderByCreatedAtDesc(
                        galleryId, pageable)
                .map(this::mapComment);
    }

    // ================= HELPER METHODS =================

    private Gallery getActiveGallery(Long galleryId) {

        return galleryRepository.findByIdAndActiveTrue(galleryId)
                .orElseThrow(() ->
                        new RuntimeException("Gallery not found"));
    }

    private GalleryResponseDTO mapGallery(
            Gallery gallery,
            Long currentUserId) {

        long totalLikes = galleryLikeRepository
                .countByGalleryId(gallery.getId());

        long totalComments = galleryCommentRepository
                .countByGalleryIdAndActiveTrue(gallery.getId());

        boolean liked = currentUserId != null &&
                galleryLikeRepository.existsByGalleryIdAndUserId(
                        gallery.getId(), currentUserId);

        return GalleryResponseDTO.builder()
                .id(gallery.getId())
                .title(gallery.getTitle())
                .description(gallery.getDescription())
                .type(gallery.getType())
                .mediaUrl(gallery.getMediaUrl())
                .thumbnailUrl(gallery.getThumbnailUrl())
                .userId(gallery.getUser().getId())
                .totalLikes(totalLikes)
                .totalComments(totalComments)
                .likedByCurrentUser(liked)
                .createdAt(gallery.getCreatedAt())
                .build();
    }

    private GalleryCommentResponseDTO mapComment(
            GalleryComment comment) {

        return GalleryCommentResponseDTO.builder()
                .id(comment.getId())
                .galleryId(comment.getGallery().getId())
                .userId(comment.getUser().getId())
                .comment(comment.getComment())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }
}