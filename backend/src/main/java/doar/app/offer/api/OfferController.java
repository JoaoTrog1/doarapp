package doar.app.offer.api;

import doar.app.offer.api.dto.BasicOfferDTO;
import doar.app.offer.api.dto.CreateOfferDTO;
import doar.app.offer.api.dto.OfferDTO;
import doar.app.offer.api.dto.UpdateOfferDTO;
import doar.app.offer.domain.OfferCategory;
import doar.app.offer.service.OfferService;
import doar.app.shared.dto.ApiResponseDTO;
import doar.app.shared.security.UserDetailsImp;
import doar.app.shared.swagger.ApiCreateOperation;
import doar.app.shared.swagger.ApiDeleteOperation;
import doar.app.shared.swagger.ApiGetOperation;
import doar.app.shared.swagger.ApiUpdateOperation;
import doar.app.user.api.dto.UpdateUserDTO;
import doar.app.user.api.dto.UserDTO;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("offers")
@Tag(name = "OfferController - Offer operations")
public class OfferController {

    private final OfferService offerService;

//    @GetMapping("/nearby")
//    public ResponseEntity<Page<BasicOfferDTO>> findNearbyOffers(
//            @RequestParam Double userLat,
//            @RequestParam Double userLon,
//            @RequestParam(defaultValue = "5.0") Double radiusKm,
//            @RequestParam(required = false) OfferCategory category,
//            @RequestParam(required = false) String name,
//            Pageable pageable
//    ) {
//        Page<BasicOfferDTO> nearbyOffersPage = offerService.findNearby(
//                userLat, userLon, radiusKm, category, name, pageable
//        );
//        return ResponseEntity.ok(nearbyOffersPage);
//    }

    @ApiGetOperation(
            summary = "List all nearby offers"
    )
    @GetMapping("/nearby")
    public ResponseEntity<Page<BasicOfferDTO>> findNearbyOffers(
            @RequestParam Double userLat,
            @RequestParam Double userLon,
            @RequestParam(defaultValue = "5.0") Double radiusKm,
            @RequestParam(required = false) OfferCategory category,
            @RequestParam(required = false) String name,
            @PageableDefault(sort = "distance", direction = Sort.Direction.ASC)
            Pageable pageable,
            @AuthenticationPrincipal Object principal
    ) {
        UUID searcherUserId = null;
        if (principal instanceof UserDetailsImp) {
            searcherUserId = ((UserDetailsImp) principal).getId();
        }

        Page<BasicOfferDTO> offersPage = offerService.findNearby(
                userLat, userLon, radiusKm, category, name, pageable, searcherUserId
        );

        return ResponseEntity.ok(offersPage);
    }

    @Deprecated
    @ApiCreateOperation(
            summary = "Create a new offer",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDTO<OfferDTO>> create(
            @RequestPart("offer") @Valid CreateOfferDTO offerDTO,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        OfferDTO createOffer = offerService.create(offerDTO, principal.getId(), images);
        return ApiResponseDTO.created(createOffer, "Offer created successfully!");
    }

    @ApiUpdateOperation(
            summary = "Update a offer",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PatchMapping(value = "{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDTO<OfferDTO>> update(
            @PathVariable UUID id,
            @RequestPart("offer") @Valid UpdateOfferDTO offerDTO,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        OfferDTO updatedOffer = offerService.update(id, offerDTO, principal.getId(), images);
        return ApiResponseDTO.ok(updatedOffer, "Offer updated successfully!");
    }

    @ApiDeleteOperation(
            summary = "Delete a offer",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @DeleteMapping(value = "{id}")
    public ResponseEntity<ApiResponseDTO<Void>> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        offerService.delete(id, principal.getId());
        return ApiResponseDTO.ok(null, "Offer deleted successfully!");
    }

    @ApiGetOperation(
            summary = "Get offer by id",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<OfferDTO>> getById(
            @PathVariable UUID id
    ) {
        OfferDTO offer = offerService.findById(id);
        return ApiResponseDTO.ok(offer, "Offer found successfully!");
    }

}
