package doar.app.offer.api.dto;

import doar.app.image.api.dto.SummaryImageDTO;
import doar.app.offer.domain.OfferCategory;
import doar.app.offer.domain.OfferStatus;

import java.util.List;
import java.util.UUID;

public record BasicOfferDTO(
        UUID id,
        String name,
        String description,
        Double distanceKm,
        OfferCategory offerCategory,
        OfferStatus offerStatus,
        List<SummaryImageDTO> images
) {}