package doar.app.offer.api.dto;

import doar.app.image.api.dto.SummaryImageDTO;
import doar.app.offer.domain.OfferCategory;
import doar.app.offer.domain.OfferStatus;
import doar.app.user.api.dto.SummaryUserDTO;

import java.util.List;
import java.util.UUID;

public record OfferDTO(
        UUID id,
        String name,
        String description,
        Double latitude,
        Double longitude,
        OfferCategory offerCategory,
        OfferStatus offerStatus,
        List<SummaryImageDTO> images,
        SummaryUserDTO owner
) {}
