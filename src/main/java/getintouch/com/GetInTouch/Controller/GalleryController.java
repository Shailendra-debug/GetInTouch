package getintouch.com.GetInTouch.Controller;

import getintouch.com.GetInTouch.DTO.Gallery.*;
import getintouch.com.GetInTouch.Entity.Gallery.GalleryType;
import getintouch.com.GetInTouch.Service.File.FileUploadService;
import getintouch.com.GetInTouch.Service.Gallery.GalleryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/gallery")
@RequiredArgsConstructor
@Tag(name = "Gallery API", description = "Photo Gallery, Video Gallery, Likes and Comments")
public class GalleryController {

    private final GalleryService galleryService;
    private final FileUploadService fileUploadService;

    // ================= CREATE GALLERY =================

    @Operation(
            summary = "Create Gallery",
            description = "Admin can upload a photo or add a video to gallery."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Gallery created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<GalleryResponseDTO> createGallery(
            @Valid @RequestBody GalleryRequestDTO request,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                galleryService.createGallery(request, userId)
        );
    }

    // ================= UPDATE GALLERY =================

    @Operation(summary = "Update Gallery")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{galleryId}")
    public ResponseEntity<GalleryResponseDTO> updateGallery(
            @PathVariable Long galleryId,
            @Valid @RequestBody GalleryRequestDTO request) {

        return ResponseEntity.ok(
                galleryService.updateGallery(galleryId, request)
        );
    }

    // ================= DELETE GALLERY =================

    @Operation(summary = "Delete Gallery")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{galleryId}")
    public ResponseEntity<String> deleteGallery(
            @PathVariable Long galleryId) {

        galleryService.deleteGallery(galleryId);

        return ResponseEntity.ok("Gallery deleted successfully");
    }

    // ================= GET ALL GALLERY =================

    @Operation(
            summary = "Get All Gallery",
            description = "Get all active photos and videos with pagination."
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping
    public ResponseEntity<Page<GalleryResponseDTO>> getAllGallery(
            @PageableDefault(
                    page = 0,
                    size = 100,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                galleryService.getAllGallery(pageable, userId)
        );
    }

    // ================= GET BY TYPE =================

    @Operation(
            summary = "Get Gallery By Type",
            description = "Filter gallery by PHOTO or VIDEO."
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/type/{type}")
    public ResponseEntity<Page<GalleryResponseDTO>> getGalleryByType(
            @PathVariable GalleryType type,
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                galleryService.getGalleryByType(type, pageable, userId)
        );
    }

    // ================= SEARCH GALLERY =================

    @Operation(summary = "Search Gallery By Title")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<Page<GalleryResponseDTO>> searchGallery(
            @RequestParam String title,
            @PageableDefault(size = 10) Pageable pageable,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                galleryService.searchGallery(title, pageable, userId)
        );
    }

    // ================= GET BY ID =================

    @Operation(summary = "Get Gallery By ID")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{galleryId}")
    public ResponseEntity<GalleryResponseDTO> getGalleryById(
            @PathVariable Long galleryId,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                galleryService.getGalleryById(galleryId, userId)
        );
    }

    // ================= LIKE / UNLIKE =================

    @Operation(
            summary = "Like / Unlike Gallery",
            description = "Toggle like status for a photo or video."
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/{galleryId}/like")
    public ResponseEntity<GalleryLikeResponseDTO> toggleLike(
            @PathVariable Long galleryId,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                galleryService.toggleLike(galleryId, userId)
        );
    }

    // ================= ADD COMMENT =================

    @Operation(summary = "Add Comment")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/{galleryId}/comments")
    public ResponseEntity<GalleryCommentResponseDTO> addComment(
            @PathVariable Long galleryId,
            @Valid @RequestBody GalleryCommentRequestDTO request,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                galleryService.addComment(galleryId, request, userId)
        );
    }

    // ================= UPDATE COMMENT =================

    @Operation(summary = "Update Comment")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PutMapping("/comments/{commentId}")
    public ResponseEntity<GalleryCommentResponseDTO> updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody GalleryCommentRequestDTO request,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                galleryService.updateComment(commentId, request, userId)
        );
    }

    // ================= DELETE COMMENT =================

    @Operation(summary = "Delete Comment")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<String> deleteComment(
            @PathVariable Long commentId,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        galleryService.deleteComment(commentId, userId);

        return ResponseEntity.ok("Comment deleted successfully");
    }

    // ================= GET COMMENTS =================

    @Operation(summary = "Get Gallery Comments")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{galleryId}/comments")
    public ResponseEntity<Page<GalleryCommentResponseDTO>> getComments(
            @PathVariable Long galleryId,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                galleryService.getComments(galleryId, pageable)
        );
    }

    // ================= GET USER ID =================

    private Long getUserId(Authentication authentication) {

        if (authentication == null ||
                authentication.getPrincipal() == null) {
            throw new RuntimeException("User not authenticated");
        }

        // Adjust according to your JWT principal implementation.
        return Long.valueOf(authentication.getName());
    }


    @Operation(
            summary = "Upload Gallery Media",
            description = "Upload photo or video file to Cloudflare R2"
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(
            value = "/upload_gallery",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> uploadGallery(
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type) {

        String folder;

        if ("PHOTO".equalsIgnoreCase(type)) {
            folder = "gallery/photos";
        } else if ("VIDEO".equalsIgnoreCase(type)) {
            folder = "gallery/videos";
        } else {
            throw new IllegalArgumentException(
                    "Invalid gallery type. Use PHOTO or VIDEO"
            );
        }

        return ResponseEntity.ok(
                fileUploadService.uploadFile(file, folder)
        );
    }


    @Operation(
            summary = "Upload Gallery Thumbnail",
            description = "Upload gallery thumbnail image to Cloudflare R2"
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(
            value = "/upload_gallery_thumbnail",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> uploadGalleryThumbnail(
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                fileUploadService.uploadFile(file, "gallery/thumbnails")
        );
    }


}