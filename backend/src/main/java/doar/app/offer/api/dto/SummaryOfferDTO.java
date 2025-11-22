package doar.app.offer.api.dto;

import doar.app.offer.domain.OfferCategory;

import java.util.UUID;

public record SummaryOfferDTO(
        UUID id,
        String name,
        OfferCategory offerCategory
) {}