package doar.app.offer.api;

import doar.app.offer.api.dto.CreateOfferDTO;
import doar.app.offer.api.dto.OfferDTO;
import doar.app.offer.service.OfferService;
import doar.app.shared.dto.ApiResponseDTO;
import doar.app.shared.security.UserDetailsImp;
import doar.app.shared.swagger.ApiCreateOperation;
import doar.app.shared.swagger.ApiGetOperation;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/users/{userId}/offers") @RequiredArgsConstructor
@Tag(name = "UserOfferController - User offers operations")
public class UserOfferController {

    private final OfferService offerService;

    @ApiCreateOperation(
            summary = "Create a new offer",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDTO<OfferDTO>> create(
            @RequestPart("offer") @Valid CreateOfferDTO offerDTO,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @PathVariable("userId") UUID userId
    ) {
        OfferDTO createOffer = offerService.create(offerDTO, userId, images);
        return ApiResponseDTO.created(createOffer, "Offer created successfully!");
    }

    @ApiGetOperation(
            summary = "Get all offers of a user",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping
    public ResponseEntity<ApiResponseDTO<Page<OfferDTO>>> getAll(
            @RequestParam(value = "q", defaultValue = "") String q,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            @PathVariable("userId") UUID userId
    ) {
        Page<OfferDTO> offers = offerService.findAll(q, pageable, userId);
        return ApiResponseDTO.ok(offers, "Offer found successfully!");
    }

}
