package getintouch.com.GetInTouch.Controller.Public;

import getintouch.com.GetInTouch.DTO.Gallery.GalleryResponseDTO;
import getintouch.com.GetInTouch.Service.Gallery.GalleryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/gallery")
@RequiredArgsConstructor
@Tag(name = "Public Gallery API", description = "Public Gallery APIs")
public class PublicGalleryController {

    private final GalleryService galleryService;

    // GET ALL GALLERY
    @Operation(
            summary = "Get All Public Gallery",
            description = "Get all active photos and videos with pagination."
    )
    @GetMapping
    public ResponseEntity<Page<GalleryResponseDTO>> getAllGallery(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                galleryService.getAllGallery(pageable, null)
        );
    }

    // GET GALLERY BY ID
    @Operation(
            summary = "Get Public Gallery By ID",
            description = "Get active gallery details by gallery ID."
    )
    @GetMapping("/{galleryId}")
    public ResponseEntity<GalleryResponseDTO> getGalleryById(
            @PathVariable Long galleryId) {

        return ResponseEntity.ok(
                galleryService.getGalleryById(galleryId, null)
        );
    }
}
