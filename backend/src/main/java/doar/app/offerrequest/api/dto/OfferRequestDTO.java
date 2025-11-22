package doar.app.offerrequest.api.dto;

import doar.app.offerrequest.domain.OfferRequestStatus;
import doar.app.offer.api.dto.SummaryOfferDTO;
import doar.app.user.api.dto.SummaryUserDTO;

import java.time.Instant;
import java.util.UUID;

public record OfferRequestDTO(
        UUID id,
        Instant requestedAt,
        OfferRequestStatus status,
        SummaryUserDTO requester,
        SummaryOfferDTO offer,
        SummaryUserDTO owner
) {
}
