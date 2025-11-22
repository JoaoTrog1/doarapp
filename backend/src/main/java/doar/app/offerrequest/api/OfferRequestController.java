package doar.app.offerrequest.api;

import doar.app.offerrequest.api.dto.OfferRequestDTO;
import doar.app.offerrequest.service.OfferRequestService;
import doar.app.shared.dto.ApiResponseDTO;
import doar.app.shared.security.UserDetailsImp;
import doar.app.shared.swagger.ApiCreateOperation;
import doar.app.shared.swagger.ApiUpdateOperation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController @RequestMapping("offers/{offerId}/requests") @RequiredArgsConstructor
public class OfferRequestController {

    private final OfferRequestService offerRequestService;

    @ApiCreateOperation(
            summary = "Create a new request for a offer",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping
    public ResponseEntity<ApiResponseDTO<OfferRequestDTO>> create(
            @PathVariable("offerId") UUID offerId,
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        OfferRequestDTO response = offerRequestService.create(offerId, principal.getId());
        return  ApiResponseDTO.created(response, "Offer request created successfully!");
    }

    @ApiUpdateOperation(
            summary = "Accept a offer request",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/{requestId}/accept")
    public void accept(
            @PathVariable("offerId") UUID offerId,
            @PathVariable("requestId") UUID requestId,
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        offerRequestService.accept(offerId, requestId, principal.getId());
    }

    @ApiUpdateOperation(
            summary = "Reject a offer request",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/{requestId}/reject")
    public void reject(
            @PathVariable("offerId") UUID offerId,
            @PathVariable("requestId") UUID requestId,
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        offerRequestService.reject(offerId, requestId, principal.getId());
    }

    @ApiUpdateOperation(
            summary = "Cancel a offer request",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/{requestId}/cancel")
    public void cancel(
            @PathVariable("requestId") UUID requestId,
            @AuthenticationPrincipal UserDetailsImp principal
    ) {
        offerRequestService.cancel(requestId, principal.getId());
    }

}
