package doar.app.offerrequest.api;

import doar.app.offerrequest.api.dto.OfferRequestDTO;
import doar.app.offerrequest.service.OfferRequestService;
import doar.app.shared.dto.ApiResponseDTO;
import doar.app.shared.swagger.ApiGetOperation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users/{userId}/offer-requests")
@RequiredArgsConstructor
@Tag(name = "UserOfferRequestController - Operations for user's offer requests")
public class UserOfferRequestController {

    private final OfferRequestService offerRequestService;

    @ApiGetOperation(
            summary = "Get all requests received for all offers of a user",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/received")
    public ResponseEntity<ApiResponseDTO<Page<OfferRequestDTO>>> getReceivedRequests(
            @PathVariable("userId") UUID userId,
            @PageableDefault(size = 10, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<OfferRequestDTO> requests = offerRequestService.findAllRequestsForUserOffers(userId, pageable);
        return ApiResponseDTO.ok(requests, "Received requests found successfully!");
    }

    @ApiGetOperation(
            summary = "Get all requests made by a user",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/made")
    public ResponseEntity<ApiResponseDTO<Page<OfferRequestDTO>>> getMadeRequests(
            @PathVariable("userId") UUID userId,
            @PageableDefault(size = 10, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<OfferRequestDTO> requests = offerRequestService.findAllRequestsMadeByUser(userId, pageable);
        return ApiResponseDTO.ok(requests, "Made requests found successfully!");
    }
}